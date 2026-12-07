package server.boundary;

import javafx.application.Application;
import javafx.stage.Stage;
import server.control.CrisisSyncServer;
import server.control.ServerLauncher;

import java.util.List;

public class ServerApp extends Application {
    private CrisisSyncServer server;

    @Override
    public void start(Stage stage) throws Exception {
        List<String> args = getParameters().getRaw();
        int port = args.isEmpty() ? 5555 : Integer.parseInt(args.get(0));

        ServerMonitorScreen screen = new ServerMonitorScreen();
        screen.show(stage);

        server = ServerLauncher.createServer(port);
        server.setListener(screen);
        server.listen();
    }

    @Override
    public void stop() throws Exception {
        if (server != null) {
            server.close();          // stop listening and free port 5555
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}