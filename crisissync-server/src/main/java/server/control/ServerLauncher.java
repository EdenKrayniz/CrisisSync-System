package server.control;

import ocsf.server.AbstractServer;
import server.dao.DatabaseConnector;
import server.dao.EquipmentDAO;

import java.io.IOException;

public final class ServerLauncher {

    static final int DEFAULT_PORT = 5555;

    private ServerLauncher() throws IOException {
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        EquipmentDAO dao = new EquipmentDAO(new DatabaseConnector());
        ResourceController controller = new ResourceController(dao);
        CrisisSyncServer server = new CrisisSyncServer(port, controller);
        server.listen();
    }
}