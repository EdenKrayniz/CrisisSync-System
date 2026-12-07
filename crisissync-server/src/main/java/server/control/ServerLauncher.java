package server.control;

import server.dao.DatabaseConnector;
import server.dao.EquipmentDAO;

import java.io.IOException;

public final class ServerLauncher {

    static final int DEFAULT_PORT = 5555;

    private ServerLauncher(){
    }

    public static CrisisSyncServer createServer(int port) {
        EquipmentDAO dao = new EquipmentDAO(new DatabaseConnector());
        ResourceController controller = new ResourceController(dao);
        return new CrisisSyncServer(port, controller);
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        createServer(port).listen();
    }
}