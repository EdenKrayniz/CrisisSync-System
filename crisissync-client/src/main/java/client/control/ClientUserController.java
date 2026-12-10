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
     * Attempts to connect the user to the server.
     *
     * @param host the server IP address
     * @param port the server port number
     * @return null on success, or an error message on failure
     */
    public String logIn(String host, int port)
    {
        try
        {
            client.connect(host, port);
            return null;
        }
        catch (IOException e)
        {
            e.printStackTrace();
            return "Unable to connect to the server. Please check the server address and port and try again.";
        }
    }
}
