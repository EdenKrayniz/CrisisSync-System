package client.control;

import common.protocol.MessageType;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import java.util.concurrent.CompletableFuture;
import common.entity.EquipmentStatus;
import common.protocol.UpdateEquipmentRequest;
import common.entity.Equipment;
import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;
import il.ac.braude.ocsfplus.protocol.ResponseStatus;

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
     * @return a future containing the list of equipment records
     */
    public CompletableFuture<List<Equipment>> loadAllEquipment()
    {
        CompletableFuture<MessageEnvelope> responseFuture =
                client.sendRequest(MessageType.GET_ALL_EQUIPMENT, null);

        return responseFuture.thenApply(
                response -> this.extractEquipmentList(response));
    }

    /**
     * Extracts the equipment list from the server response.
     *
     * @param response the server response envelope
     * @return the extracted equipment list
     * @throws IllegalStateException if the request failed or the equipment list is missing
     */
    private List<Equipment> extractEquipmentList(MessageEnvelope response)
    {
        if (!response.isOk())
        {
            throw new IllegalStateException(response.getErrorMessage());
        }
        ArrayList<?> payload = response.payloadAs(ArrayList.class);
        if (payload == null)
        {
            throw new IllegalStateException(
                    "Equipment list is missing from the server response");
        }
        List<Equipment> items = new ArrayList<>();
        for (Object item : payload)
        {
            items.add((Equipment) item);
        }
        return items;
    }
    /**
     * Requests an equipment update using optimistic locking.
     *
     * @param equipmentId the equipment identifier
     * @param newStatus the requested equipment status
     * @param stationId the requested station identifier
     * @param expectedVersion the version observed by the client
     * @return a future containing the equipment update result
     */
    public CompletableFuture<EquipmentUpdateResult> updateEquipment(
            int equipmentId, EquipmentStatus newStatus,
            int stationId, int expectedVersion)
    {
        UpdateEquipmentRequest request = new UpdateEquipmentRequest(
                equipmentId, newStatus, stationId, expectedVersion);
        CompletableFuture<MessageEnvelope> responseFuture =
                client.sendRequest(MessageType.UPDATE_EQUIPMENT, request);
        return responseFuture.thenApply(
                response -> this.extractUpdateResult(response));
    }

    /**
     * Determines the equipment update result from the server response.
     *
     * @param response the server response envelope
     * @return the result of the equipment update
     */
    private EquipmentUpdateResult extractUpdateResult(MessageEnvelope response)
    {
        if (response.isOk())
        {
            return EquipmentUpdateResult.SUCCESS;
        }
        if (response.getStatus() == ResponseStatus.CONFLICT)
        {
            return EquipmentUpdateResult.CONFLICT;
        }
        System.err.println(response.getErrorMessage());
        return EquipmentUpdateResult.FAILURE;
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
                    push -> this.handleResourceUpdate(push));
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