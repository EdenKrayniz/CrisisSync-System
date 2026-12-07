package server.control;

import common.entity.Equipment;
import common.protocol.MessageType;
import common.protocol.UpdateEquipmentRequest;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.server.EnhancedServer;
import ocsf.server.ConnectionToClient;

import java.util.List;

public class CrisisSyncServer extends EnhancedServer {
    private final ResourceController controller;
    private ServerActivityListener listener;            // empty until a screen connects

    public void setListener(ServerActivityListener listener) {
        this.listener = listener;
    }

    public CrisisSyncServer(int port, ResourceController controller) {
        super(port);
        this.controller = controller;
        registerHandlers();
    }

    private void registerHandlers() {
        registerHandler(MessageType.GET_ALL_EQUIPMENT, this::handleGetAll);
        registerHandler(MessageType.UPDATE_EQUIPMENT, this::handleUpdate);
    }

    private MessageEnvelope handleGetAll(MessageEnvelope request, ConnectionToClient client) throws Exception {
        String clientId = getSessionManager().getClientId(client);
        // line 1: ask the controller for all the equipment
        List<Equipment> items = controller.getAllEquipment();
        log(clientId + " READ: SELECT all equipment: " + items.size() + " items.");
        // line 2: return an OK reply with the list
        return MessageEnvelope.ok(request, MessageEnvelope.serializableList(items));
    }

    private MessageEnvelope handleUpdate(MessageEnvelope request, ConnectionToClient client) throws Exception {
        String clientId = getSessionManager().getClientId(client);
        // open the envelope
        UpdateEquipmentRequest req = request.payloadAs(UpdateEquipmentRequest.class);
        log(clientId + " UPDATE request: item " + req.equipmentId() +  " -> "+ req.newStatus() + ", station " + req.stationId() + ", saw version: " + req.expectedVersion());
        // try to update in the DB, through the controller
        boolean updated = controller.updateEquipment(req.equipmentId(), req.newStatus(),req.stationId(), req.expectedVersion());
        //if it failed → reply CONFLICT
        if(!updated) {
            log(clientId + " BLOCKED: item " + req.equipmentId() + " was changed by another dispatcher");
            return MessageEnvelope.conflict(request, "Item " + req.equipmentId() + " was changed by another dispatcher or is not available");
        }
        //if it worked → read the item again, push to everyone, reply OK
        //read item again, as it is now
        Equipment item = controller.getEquipment(req.equipmentId());
        log(clientId + " WON: item " + req.equipmentId() + " updated, now version " + item.getVersion());
        MessageEnvelope update = MessageEnvelope.push(MessageType.EQUIPMENT_UPDATED, item);
        // push it to everyone
        getSessionManager().broadcast(update);
        // reply OK to the dispatcher who won  → like handleGetAll, but the cargo is the item
        return MessageEnvelope.ok(request, item);
    }

    @Override
    protected void serverStarted() {
        super.serverStarted();
        log("CrisisSync server listening on port " + getPort());
    }

    @Override
    protected void onClientConnected(String clientId, ConnectionToClient client) {
        String ip = client.getInetAddress().getHostAddress();
        String host = client.getInetAddress().getHostName();
        client.setInfo("ip", ip);
        client.setInfo("host", host);
        log("Client connected: " + clientId + " from " + ip + " (" + host + ")");
        if(listener != null) {
            listener.showClientConnected(clientId, ip, host);
        }
    }

    @Override
    protected void onClientDisconnected(String clientId, ConnectionToClient client, String reason) {
        log("Client disconnected: " + clientId + " from " + client.getInfo("ip") +
                " (" + client.getInfo("host") + ") reason: " + reason);
        if(listener != null) {
            listener.showClientDisconnected(clientId);
        }
    }

    private void log(String line) {
        System.out.println(line);
        if (listener != null) {
            listener.appendLog(line);
        }
    }
}
