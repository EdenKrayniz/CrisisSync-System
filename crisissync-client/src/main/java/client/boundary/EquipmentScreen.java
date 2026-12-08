package client.boundary;

import client.control.ClientResourceController;
import common.entity.Equipment;
import common.entity.EquipmentStatus;
import javafx.scene.control.TableView;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import common.entity.EquipmentType;
import javafx.scene.control.TableColumn;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.time.LocalDateTime;
import java.util.List;
import javafx.scene.control.Alert;
import il.ac.braude.ocsfplus.protocol.ResponseStatus;
import javafx.application.Platform;
import java.util.ArrayList;


/**
 * Displays equipment records and allows users
 * to update equipment details.
 */
public class EquipmentScreen
{
    private final ClientResourceController resourceController;
    private final List<Equipment> pendingUpdates = new ArrayList<>();
    private Equipment selectedEquipment;
    private boolean refreshingTable = false;
    private boolean updateInProgress = false;
    private boolean equipmentLoading = false;
    private TableView<Equipment> equipmentTable;
    private ComboBox<EquipmentStatus> statusComboBox;
    private TextField stationIdField;
    private Button updateButton;
    private Label messageLabel;

    /**
     * Creates the equipment management screen.
     *
     * @param resourceController the controller responsible
     *                           for equipment operations
     */
    public EquipmentScreen(ClientResourceController resourceController)
    {
        this.resourceController = resourceController;
    }

    /**
     * Creates the graphical view of the equipment management screen.
     *
     * @return the layout containing the screen components
     */
    public VBox createView()
    {
        Label titleLabel = new Label("CrisisSync - Equipment Management");
        equipmentTable = new TableView<>();
        configureTable();
        statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll(EquipmentStatus.values());
        statusComboBox.setPromptText("Select status");
        stationIdField = new TextField();
        stationIdField.setPromptText("Enter station ID");
        updateButton = new Button("Update Equipment");
        updateButton.setDisable(true);
        updateButton.setOnAction(event -> onUpdate());
        messageLabel = new Label();
        configureSelectionListener();
        VBox layout = new VBox(10, titleLabel, equipmentTable,
                statusComboBox, stationIdField, updateButton, messageLabel);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        registerEquipmentUpdates();
        loadEquipment();
        return layout;
    }

    /**
     * Configures the equipment table columns and defines
     * how equipment attributes are displayed in each column.
     */
    private void configureTable()
    {
        TableColumn<Equipment, Integer> idColumn =
                new TableColumn<>("Equipment ID");
        idColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getEquipmentId()));
        TableColumn<Equipment, EquipmentType> typeColumn =
                new TableColumn<>("Type");
        typeColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getType()));
        TableColumn<Equipment, EquipmentStatus> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getStatus()));
        TableColumn<Equipment, Integer> stationColumn =
                new TableColumn<>("Station ID");
        stationColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getCurrentStationId()));
        TableColumn<Equipment, Integer> engineHoursColumn =
                new TableColumn<>("Engine Hours");
        engineHoursColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getEngineHours()));
        TableColumn<Equipment, LocalDateTime> lastUpdateColumn =
                new TableColumn<>("Last Status Update");
        lastUpdateColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getLastStatusUpdate()));
        TableColumn<Equipment, Integer> versionColumn =
                new TableColumn<>("Version");
        versionColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getVersion()));
        equipmentTable.getColumns().add(idColumn);
        equipmentTable.getColumns().add(typeColumn);
        equipmentTable.getColumns().add(statusColumn);
        equipmentTable.getColumns().add(stationColumn);
        equipmentTable.getColumns().add(engineHoursColumn);
        equipmentTable.getColumns().add(lastUpdateColumn);
        equipmentTable.getColumns().add(versionColumn);
    }

    /**
     * Configures the equipment selection listener
     * and populates the update form with the selected equipment details.
     */
    private void configureSelectionListener()
    {
        equipmentTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) ->
                {
                    if (refreshingTable)
                    {
                        return;
                    }
                    selectedEquipment = newValue;
                    if (newValue != null)
                    {
                        statusComboBox.setValue(newValue.getStatus());
                        stationIdField.setText(
                                String.valueOf(newValue.getCurrentStationId()));
                    }
                    else
                    {
                        statusComboBox.setValue(null);
                        stationIdField.clear();
                    }
                    updateButton.setDisable(newValue == null || updateInProgress || equipmentLoading);
                });
    }

    /**
     * Requests equipment records from the server,
     * displays the response and applies pending updates.
     */
    private void loadEquipment()
    {
        if (equipmentLoading)
        {
            return;
        }
        equipmentLoading = true;
        updateButton.setDisable(true);
        resourceController.loadAllEquipment().whenComplete((response, error) ->
        {
            Platform.runLater(() ->
            {
                try
                {
                    if (error != null)
                    {
                        showError("Unable to load equipment data");
                        error.printStackTrace();
                    }
                    else if (response.isOk())
                    {
                        List<Equipment> items = new ArrayList<>();

                        for (Object item : response.payloadAs(ArrayList.class))
                        {
                            items.add(Equipment.class.cast(item));
                        }

                        showEquipment(items);
                    }
                    else
                    {
                        showError("Unable to load equipment data");
                        System.err.println(response.getErrorMessage());
                    }

                    for (Equipment equipment : pendingUpdates)
                    {
                        refreshEquipment(equipment);
                    }
                }
                catch (RuntimeException e)
                {
                    showError("Unable to load equipment data");
                    e.printStackTrace();
                }
                finally
                {
                    equipmentLoading = false;
                    pendingUpdates.clear();
                    updateButton.setDisable(selectedEquipment == null ||
                            updateInProgress);
                }
            });
        });
    }

    /**
     * Validates the selected equipment and the update form
     * before sending an update request to the server.
     */
    public void onUpdate()
    {
        if (selectedEquipment == null)
        {
            showError("Please select equipment");
            return;
        }
        EquipmentStatus newStatus = statusComboBox.getValue();
        if (newStatus == null)
        {
            showError("Please select a status");
            return;
        }
        int stationId;
        try
        {
            stationId = Integer.parseInt(stationIdField.getText().trim());
        }
        catch (NumberFormatException e)
        {
            showError("Station ID must be an integer");
            return;
        }
        if (stationId <= 0)
        {
            showError("Station ID must be positive");
            return;
        }
        messageLabel.setText("");
        updateInProgress = true;
        updateButton.setDisable(true);
        resourceController.updateEquipment(
                selectedEquipment.getEquipmentId(),
                newStatus,
                stationId,
                selectedEquipment.getVersion()
        ).whenComplete((response, error) ->
        {
            Platform.runLater(() ->
            {
                updateInProgress = false;
                updateButton.setDisable(selectedEquipment == null);
                if (error != null)
                {
                    showError("Unable to update equipment");
                    error.printStackTrace();
                }
                else if (response.isOk())
                {
                    clearEquipmentSelection();
                    showSuccess("Equipment updated successfully");
                }
                else if (response.getStatus() == ResponseStatus.CONFLICT)
                {
                    clearEquipmentSelection();
                    showConflict(response.getErrorMessage());
                    loadEquipment();
                }
                else
                {
                    showError(response.getErrorMessage());
                }
            });
        });
    }

    /**
     * Replaces an equipment record with its updated version.
     *
     * @param updatedEquipment the updated equipment received from the server
     */
    private void refreshEquipment(Equipment updatedEquipment)
    {
        for (int i = 0; i < equipmentTable.getItems().size(); i++)
        {
            Equipment currentEquipment = equipmentTable.getItems().get(i);
            if (currentEquipment.getEquipmentId() ==
                    updatedEquipment.getEquipmentId())
            {
                if (updatedEquipment.getVersion() >
                        currentEquipment.getVersion())
                {
                    refreshingTable = true;
                    try
                    {
                        equipmentTable.getItems().set(i, updatedEquipment);
                    }
                    catch (RuntimeException e)
                    {
                        showError("Unable to refresh equipment data");
                        e.printStackTrace();
                    }
                    finally
                    {
                        refreshingTable = false;
                    }
                }
                return;
            }
        }
    }

    /**
     * Registers the screen for equipment updates
     * and stores incoming updates while equipment is loading.
     */
    private void registerEquipmentUpdates()
    {
        try
        {
            resourceController.setEquipmentUpdateListener(equipment ->
            {
                Platform.runLater(() ->
                {
                    if (equipmentLoading)
                    {
                        pendingUpdates.add(equipment);
                    }
                    else
                    {
                        refreshEquipment(equipment);
                    }
                });
            });
        }
        catch (IllegalStateException e)
        {
            showError("Unable to receive automatic equipment updates");
            e.printStackTrace();
        }
    }

    /**
     * Clears the equipment selection and resets the update form.
     */
    private void clearEquipmentSelection()
    {
        equipmentTable.getSelectionModel().clearSelection();
        selectedEquipment = null;
        statusComboBox.setValue(null);
        stationIdField.clear();
        updateButton.setDisable(true);
    }

    /**
     * Displays the given equipment records in the table.
     *
     * @param items the equipment records to display
     */
    public void showEquipment(List<Equipment> items)
    {
        equipmentTable.getItems().setAll(items);
    }

    /**
     * Displays an error message to the user.
     *
     * @param message the error message to display
     */
    private void showError(String message)
    {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);
    }

    /**
     * Displays a successful equipment update message.
     *
     * @param message the success message to display
     */
    public void showSuccess(String message)
    {
        messageLabel.setStyle("-fx-text-fill: green;");
        messageLabel.setText(message);
    }

    /**
     * Displays a conflict alert when the server
     * rejects an equipment update.
     *
     * @param message the conflict reason returned by the server
     */
    public void showConflict(String message)
    {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Equipment Update Conflict");
        alert.setHeaderText("Update rejected");
        alert.setContentText(message);
        alert.show();
    }



}