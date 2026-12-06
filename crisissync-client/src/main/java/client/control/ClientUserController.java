package client.control;

import java.io.IOException;

/**
 * Manages the user login process and coordinates
 * communication with the server through CrisisSyncClient.
 */
public class ClientUserController
{
    private final CrisisSyncClient client;

    /**
     * Creates a controller with the given communication client.
     *
     * @param client the client used to communicate with the server
     */
    public ClientUserController(CrisisSyncClient client)
    {
        this.client = client;
    }
    /**
     * Validates the connection details and attempts
     * to connect the user to the server.
     *
     * @param host the server IP address
     * @param port the server port number
     * @return null on success, or an error message on failure
     */
    public String logIn(String host, int port)
    {
        if (host == null || host.isBlank())
        {
            return "Server address is required";
        }

        if (port < 1 || port > 65535)
        {
            return "Port must be between 1 and 65535";
        }

        try
        {
            client.connect(host.trim(), port);
            return null;
        }
        catch (IOException e)
        {
            return "Connection failed: " + e.getMessage();
        }
    }
}
