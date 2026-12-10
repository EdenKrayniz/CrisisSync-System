package client.boundary;

import javafx.application.Application;
import javafx.stage.Stage;
import client.control.CrisisSyncClient;
import client.control.ClientUserController;
import javafx.scene.Scene;
import client.control.ClientResourceController;

/**
 * Manages the CrisisSync client application,
 * initializes its components and handles screen navigation.
 */
public class ClientApp extends Application
{
    private Stage primaryStage;
    private CrisisSyncClient client;

    /**
     * Initializes and displays the client application.
     *
     * @param primaryStage the main application window
     */
    @Override
    public void start(Stage primaryStage)
    {
        this.primaryStage = primaryStage;
        client = new CrisisSyncClient();
        ClientUserController userController = new ClientUserController(client);
        LoginScreen loginScreen = new LoginScreen(userController, this);
        Scene scene = new Scene(loginScreen.createView(), 400, 300);
        primaryStage.setTitle("CrisisSync");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Disconnects the client from the server
     * when the application is closed.
     */
    @Override
    public void stop()
    {
        if (client != null)
        {
            client.disconnect();
        }
    }

    /**
     * Launches the CrisisSync graphical client application.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args)
    {
        launch(args);
    }

    /**
     * Displays the equipment management screen
     * after a successful connection to the server.
     */
    public void showMainScreen()
    {
        ClientResourceController resourceController = new ClientResourceController(client);
        EquipmentScreen equipmentScreen = new EquipmentScreen(resourceController);
        Scene scene = new Scene(equipmentScreen.createView(), 1000, 600);
        primaryStage.setScene(scene);
    }
}