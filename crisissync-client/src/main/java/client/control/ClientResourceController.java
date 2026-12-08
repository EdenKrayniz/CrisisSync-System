package client.control;

import common.protocol.MessageType;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import java.util.concurrent.CompletableFuture;
import common.entity.EquipmentStatus;
import common.protocol.UpdateEquipmentRequest;
import common.entity.Equipment;
import java.util.function.Consumer;

/**
 * Manages client-side equipment operations
 * and coordinates communication with the server.
 */
public class ClientResourceController
{
    private final CrisisSyncClient client;
    private Consumer<Equipment> equipmentUpdateListener;

    /**
     * Creates a controller with the given communication client.
     *
     * @param client the client used to communicate with the server
     */
    public ClientResourceController(CrisisSyncClient client)
    {
        this.client = client;
    }

    /**
     * Requests all equipment records from the server.
     *
     * @return a future containing the server response
     */
    public CompletableFuture<MessageEnvelope> loadAllEquipment()
    {
        return client.sendRequest(MessageType.GET_ALL_EQUIPMENT, null);
    }

    /**
     * Requests an equipment update using optimistic locking.
     *
     * @param equipmentId the equipment identifier
     * @param newStatus the requested equipment status
     * @param stationId the requested station identifier
     * @param expectedVersion the version observed by the client
     * @return a future containing the server response
     */
    public CompletableFuture<MessageEnvelope> updateEquipment(int equipmentId, EquipmentStatus newStatus,
            int stationId, int expectedVersion)
    {
        UpdateEquipmentRequest request = new UpdateEquipmentRequest(equipmentId, newStatus, stationId, expectedVersion);
        return client.sendRequest(MessageType.UPDATE_EQUIPMENT, request);
    }

    /**
     * Registers a listener for equipment updates from the server.
     * Prevents duplicate registrations.
     *
     * @param listener the action to perform when equipment is updated
     * @throws IllegalArgumentException if the listener is null
     * @throws IllegalStateException if the communication client
     *         is not initialized
     */
    public void setEquipmentUpdateListener(Consumer<Equipment> listener)
    {
        if (listener == null)
        {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        if (equipmentUpdateListener == null)
        {
            client.onPush(MessageType.EQUIPMENT_UPDATED,
                    this::handleResourceUpdate);
        }
        this.equipmentUpdateListener = listener;
    }

    /**
     * Extracts the updated equipment from a server push
     * and forwards it to the registered listener.
     *
     * @param push the equipment update message from the server
     */
    public void handleResourceUpdate(MessageEnvelope push)
    {
        Equipment equipment = push.payloadAs(Equipment.class);
        if (equipmentUpdateListener != null && equipment != null)
        {
            equipmentUpdateListener.accept(equipment);
        }
    }

}