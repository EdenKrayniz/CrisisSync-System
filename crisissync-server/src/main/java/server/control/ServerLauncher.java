package server.control;

import ocsf.server.AbstractServer;

/**
 * Entry point of G17_Prototype_Server.jar.
 *
 * Skeleton only (task #7): it checks that the JAR was packed with everything the server needs.
 * The real OCSF server is task #12 and the Server Monitor UI is task #13.
 *
 * Usage: java -jar G17_Prototype_Server.jar [port]
 */
public final class ServerLauncher {

    static final int DEFAULT_PORT = 5555;

    private ServerLauncher() {
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        System.out.println("CrisisSync server skeleton (Group 17), port " + port);
        System.out.println("OCSF found:         " + AbstractServer.class.getName());
        System.out.println("MySQL driver found: " + isOnClasspath("com.mysql.cj.jdbc.Driver"));
        System.out.println("JavaFX found:       " + isOnClasspath("javafx.application.Application"));
    }

    static boolean isOnClasspath(String className) {
        try {
            Class.forName(className, false, ServerLauncher.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
