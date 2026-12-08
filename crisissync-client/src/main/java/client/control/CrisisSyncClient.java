package client.control;

import il.ac.braude.ocsfplus.client.EnhancedClient;
import java.io.IOException;
import common.protocol.MessageType;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import java.io.Serializable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Manages communication between the CrisisSync
 * client application and the server using OCSF+.
 */
public class CrisisSyncClient {
    private EnhancedClient client;

    /**
     * Establishes a connection to the server.
     *
     * @param host the server IP address
     * @param port the server port number
     * @throws IOException if the connection fails
     *         or the client is already connected
     */
    public void connect(String host, int port) throws IOException
    {
        if (client != null && client.isConnected())
        {
            throw new IOException("Client is already connected");
        }
        client = new EnhancedClient(host, port);
        client.connect();
    }

    /**
     * Disconnects the client from the server.
     */
    public void disconnect()
    {
        if (client != null)
        {
            client.disconnect();
        }
    }

    /**
     * Sends a request to the server asynchronously.
     *
     * @param action the type of request
     * @param payload the data sent with the request
     * @return a future containing the server response,
     *         or a failed future if the client is not connected
     */
    public CompletableFuture<MessageEnvelope> sendRequest(MessageType action, Serializable payload)
    {
        if (client == null || !client.isConnected())
        {
            return CompletableFuture.failedFuture(
                    new IOException("Client is not connected"));
        }
        return client.sendRequest(action, payload);
    }

    /**
     * Registers a listener for server push notifications.
     *
     * @param action the type of notification
     * @param listener the action to perform when a notification arrives
     * @throws IllegalStateException if the client is not initialized
     */
    public void onPush(MessageType action, Consumer<MessageEnvelope> listener)
    {
        if (client == null)
        {
            throw new IllegalStateException("Client is not initialized");
        }
        client.onPush(action, listener);
    }
}
