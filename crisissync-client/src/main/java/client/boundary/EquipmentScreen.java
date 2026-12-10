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
import client.control.EquipmentUpdateResult;
import javafx.application.Platform;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;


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
        Label statusLabel = new Label("Select New Status");
        statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll(EquipmentStatus.values());
        statusComboBox.setPromptText("Select status");
        Label stationLabel = new Label("Enter New Station ID");
        stationIdField = new TextField();
        stationIdField.setPromptText("Enter station ID");
        updateButton = new Button("Update Equipment");
        updateButton.setDisable(true);
        updateButton.setOnAction(event -> onUpdate());
        messageLabel = new Label();
        configureSelectionListener();
        VBox layout = new VBox(10, titleLabel, equipmentTable,
                statusLabel, statusComboBox,
                stationLabel, stationIdField,
                updateButton, messageLabel);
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
        idColumn.setPrefWidth(105);
        typeColumn.setPrefWidth(175);
        statusColumn.setPrefWidth(120);
        stationColumn.setPrefWidth(90);
        engineHoursColumn.setPrefWidth(110);
        lastUpdateColumn.setPrefWidth(230);
        versionColumn.setPrefWidth(75);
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
                        messageLabel.setText("");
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
     * Requests equipment records asynchronously through the controller.
     */
    private void loadEquipment()
    {
        if (equipmentLoading)
        {
            return;
        }
        equipmentLoading = true;
        updateButton.setDisable(true);
        CompletableFuture<List<Equipment>> equipmentFuture =
                resourceController.loadAllEquipment();
        equipmentFuture.whenComplete(
                (items, error) -> this.handleEquipmentResponse(items, error));
    }

    /**
     * Handles the equipment loading result, updates the table
     * and applies pending equipment updates.
     *
     * @param items the equipment list returned by the controller
     * @param error the exception if the loading operation failed
     */
    private void handleEquipmentResponse(List<Equipment> items, Throwable error)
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
                else
                {
                    showEquipment(items);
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
                updateButton.setDisable(selectedEquipment == null || updateInProgress);
            }
        });
    }

    /**
     * Replaces an equipment record with its updated version
     * while preserving the current table selection.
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
                    boolean wasSelected =
                            equipmentTable.getSelectionModel().getSelectedIndex() == i;
                    refreshingTable = true;
                    try
                    {
                        equipmentTable.getItems().set(i, updatedEquipment);

                        if (wasSelected)
                        {
                            equipmentTable.getSelectionModel().select(updatedEquipment);
                        }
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
     * Displays the given equipment records in the table.
     *
     * @param items the equipment records to display
     */
    public void showEquipment(List<Equipment> items)
    {
        equipmentTable.getItems().setAll(items);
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
        CompletableFuture<EquipmentUpdateResult> updateFuture =
                resourceController.updateEquipment(
                        selectedEquipment.getEquipmentId(),
                        newStatus,
                        stationId,
                        selectedEquipment.getVersion());
        updateFuture.whenComplete(
                (result, error) -> this.handleUpdateResponse(result, error));
    }

    /**
     * Handles the equipment update result and updates the user interface.
     *
     * @param result the result returned by the controller
     * @param error the exception if the update operation failed
     */
    private void handleUpdateResponse(EquipmentUpdateResult result, Throwable error)
    {
        Platform.runLater(() ->
        {
            updateInProgress = false;
            updateButton.setDisable(selectedEquipment == null || equipmentLoading);
            if (error != null)
            {
                showError("Unable to communicate with the server. Please try again.");
                error.printStackTrace();
            }
            else if (result == EquipmentUpdateResult.SUCCESS)
            {
                clearEquipmentSelection();
                showSuccess("Equipment updated successfully");
            }
            else if (result == EquipmentUpdateResult.CONFLICT)
            {
                clearEquipmentSelection();
                showConflict("The equipment has changed or is no longer available. Please try again.");
                loadEquipment();
            }
            else
            {
                showError("Equipment update failed. Please check the entered details and try again.");
            }
        });
    }


    /**
     * Registers the screen for equipment updates from the controller.
     */
    private void registerEquipmentUpdates()
    {
        try
        {
            Consumer<Equipment> listener =
                    equipment -> this.handleEquipmentUpdate(equipment);

            resourceController.setEquipmentUpdateListener(listener);
        }
        catch (IllegalStateException e)
        {
            showError("Automatic updates are unavailable. Equipment data may be outdated.");
            e.printStackTrace();
        }
    }

    /**
     * Handles an incoming equipment update on the JavaFX Application Thread.
     * Stores the update if equipment data is currently loading.
     *
     * @param equipment the updated equipment received from the controller
     */
    private void handleEquipmentUpdate(Equipment equipment)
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
     * @param message the conflict message to display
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