package server.boundary;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import server.control.ServerActivityListener;

public class ServerMonitorScreen extends ServerActivityListener {
    private final ObservableList<String> clients = FXCollections.observableArrayList();
    private final ListView<String> clientsList = new ListView<>(clients);
    private final TextArea logArea = new TextArea();

    public void show(Stage stage) {
        logArea.setEditable(false);
        VBox root = new VBox(10, new Label("Connected clients"), clientsList, new Label("Log"), logArea);
        root.setPadding(new Insets(10));
        stage.setTitle("CrisisSync Server Monitor");
        stage.setScene(new Scene(root, 700, 500));
        stage.show();
    }

    @Override
    public void showClientConnected(String clientId, String ip, String hostName) {
        Platform.runLater(() -> clients.add(clientId + " | " + ip + " | " + hostName + " | CONNECTED"));
    }

    @Override
    public void showClientDisconnected(String clientId) {
        Platform.runLater(() -> {
            for (int i = 0; i < clients.size(); i++) {
                String row = clients.get(i);
                if (row.startsWith(clientId + " |")) {
                    clients.set(i, row.replace("| CONNECTED", "| DISCONNECTED"));
                }
            }
        });
    }

    @Override
    public void appendLog(String line) {
        Platform.runLater(() -> logArea.appendText(line + "\n"));
    }
}