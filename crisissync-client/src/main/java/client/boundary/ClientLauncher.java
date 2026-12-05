package client.boundary;

import ocsf.client.AbstractClient;

/**
 * Entry point of G17_Prototype_Client.jar.
 *
 * Skeleton only (task #7): it checks that the JAR was packed with everything the client needs,
 * and that MySQL is NOT inside the client JAR (only the server may access the database).
 * The login screen with the server IP and port is task #14.
 *
 * Usage: java -jar G17_Prototype_Client.jar
 */
public final class ClientLauncher {

    private ClientLauncher() {
    }

    public static void main(String[] args) {
        System.out.println("CrisisSync client skeleton (Group 17)");
        System.out.println("OCSF found:                     " + AbstractClient.class.getName());
        System.out.println("JavaFX found:                   " + isOnClasspath("javafx.application.Application"));
        System.out.println("MySQL driver found (must be false): " + isOnClasspath("com.mysql.cj.jdbc.Driver"));
    }

    static boolean isOnClasspath(String className) {
        try {
            Class.forName(className, false, ClientLauncher.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
