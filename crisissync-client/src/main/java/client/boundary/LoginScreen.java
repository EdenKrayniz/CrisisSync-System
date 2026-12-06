package client.boundary;

import client.control.ClientUserController;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.application.Platform;

/**
 * Provides the graphical interface for connecting
 * to the CrisisSync server.
 */
public class LoginScreen
{
    private final ClientUserController userController;
    private TextField hostField;
    private TextField portField;
    private Button connectButton;
    private Label errorLabel;

    /**
     * Creates the login screen with the given controller.
     *
     * @param userController the controller managing the login process
     */
    public LoginScreen(ClientUserController userController)
    {
        this.userController = userController;
    }

    /**
     * Creates and returns the graphical login view.
     *
     * @return the container holding the login screen components
     */
    public VBox createView()
    {
        Label titleLabel = new Label("CrisisSync - Connect to Server");
        hostField = new TextField();
        hostField.setPromptText("Enter server IP address");
        portField = new TextField("5555");
        connectButton = new Button("Connect");
        connectButton.setOnAction(event -> onLogIn());
        errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        VBox layout = new VBox(10);
        layout.getChildren().addAll(
                titleLabel,
                new Label("Server IP Address"),
                hostField,
                new Label("Server Port"),
                portField,
                connectButton,
                errorLabel
        );
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        return layout;
    }

    /**
     * Displays an error message on the login screen.
     *
     * @param message the error message to display
     */
    public void showError(String message)
    {
        errorLabel.setText(message);
    }

    /**
     * Handles the user's login action.
     */
    public void onLogIn()
    {
        String host = hostField.getText();
        int port;
        try
        {
            port = Integer.parseInt(portField.getText().trim());
        }
        catch (NumberFormatException e)
        {
            showError("Port must be an integer");
            return;
        }
        errorLabel.setText("");
        connectButton.setDisable(true);
        Thread connectionThread = new Thread(() ->
        {
            String result = userController.logIn(host, port);
            Platform.runLater(() ->
            {
                connectButton.setDisable(false);
                if (result != null)
                {
                    showError(result);
                }
                else
                {
                    // Successful connection - screen transition will be added later.
                }
            });
        });

        connectionThread.setDaemon(true);
        connectionThread.start();
    }
}