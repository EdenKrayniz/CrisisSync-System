package server.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens connections to the MySQL database (schema crisissync_proto).
 * The password is not written in the code (the repository is public):
 * it is read from the DB_PASSWORD environment variable.
 */
public class DatabaseConnector {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/crisissync_proto"
            + "?serverTimezone=Asia/Jerusalem&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USERNAME = "root";

    private final String url;
    private final String username;

    public DatabaseConnector() {
        this.url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        this.username = System.getenv().getOrDefault("DB_USER", DEFAULT_USERNAME);
    }

    public Connection openConnection() throws SQLException {
        String password = System.getenv().getOrDefault("DB_PASSWORD", "");
        return DriverManager.getConnection(url, username, password);
    }
}
