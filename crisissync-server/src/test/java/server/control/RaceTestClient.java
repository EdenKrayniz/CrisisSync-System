package server.control;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.protocol.MessageType;
import common.protocol.UpdateEquipmentRequest;
import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Manual test for the OCSF server (#12). It is in src/test, so it is not packed into the JAR.
 *
 * Start ServerLauncher first (MySQL running, DB_PASSWORD set), then run this class.
 * It connects 3 clients, reads the table, and then the 3 clients try to reserve item 101
 * at the same moment. Exactly one must get OK and the other two CONFLICT,
 * and all 3 clients must receive the EQUIPMENT_UPDATED push.
 * At the end item 101 goes back to Available at station 1, so the test can run again.
 *
 * Usage: RaceTestClient [host] [port]    (default: localhost 5555)
 */
public class RaceTestClient {

    private static final int ITEM_ID = 101;
    private static final int HOME_STATION = 1;

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5555;

        // 1. Connect 3 clients. Each one prints every push it receives.
        List<EnhancedClient> clients = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            int clientNumber = i;
            EnhancedClient client = new EnhancedClient(host, port);
            client.onPush(MessageType.EQUIPMENT_UPDATED, push -> {
                Equipment item = push.payloadAs(Equipment.class);
                System.out.println("    client " + clientNumber + " got push EQUIPMENT_UPDATED: item "
                        + item.getEquipmentId() + " is now " + item.getStatus()
                        + ", station " + item.getCurrentStationId() + ", version " + item.getVersion());
            });
            client.connect();
            clients.add(client);
        }
        System.out.println("Connected 3 clients to " + host + ":" + port);

        // 2. READ: client 1 asks for the whole table.
        Equipment item = readItem(clients.get(0), true);
        if (item.getStatus() != EquipmentStatus.Available) {
            System.out.println("\nItem " + ITEM_ID + " is not Available, setting it back first...");
            update(clients.get(0), EquipmentStatus.Available, HOME_STATION, item.getVersion());
            Thread.sleep(300);
            item = readItem(clients.get(0), false);
        }
        int seenVersion = item.getVersion();

        // 3. RACE: all 3 clients saw the same version and press "update" at the same moment.
        System.out.println("\nRACE: 3 clients reserve item " + ITEM_ID + " at the same moment, all saw version " + seenVersion);
        CountDownLatch startTogether = new CountDownLatch(1);
        CountDownLatch allDone = new CountDownLatch(3);
        String[] results = new String[3];
        for (int i = 0; i < 3; i++) {
            int index = i;
            int station = i + 2;               // client 1 → station 2, client 2 → station 3, client 3 → station 4
            new Thread(() -> {
                try {
                    startTogether.await();
                    MessageEnvelope reply = update(clients.get(index), EquipmentStatus.Reserved, station, seenVersion);
                    results[index] = reply.getStatus()
                            + (reply.getErrorMessage() != null ? " - " + reply.getErrorMessage() : "");
                } catch (Exception ex) {
                    results[index] = "ERROR - " + ex.getMessage();
                } finally {
                    allDone.countDown();
                }
            }).start();
        }
        startTogether.countDown();
        allDone.await();
        Thread.sleep(500);                     // give the pushes time to arrive

        int okCount = 0;
        for (int i = 0; i < 3; i++) {
            System.out.println("  client " + (i + 1) + " (station " + (i + 2) + "): " + results[i]);
            if (results[i].startsWith("OK")) {
                okCount++;
            }
        }
        System.out.println(okCount == 1
                ? "PASS: exactly one client won the race"
                : "FAIL: " + okCount + " clients got OK, expected exactly 1");

        // 4. Put item 101 back, so the test can run again.
        Equipment after = readItem(clients.get(0), false);
        update(clients.get(0), EquipmentStatus.Available, HOME_STATION, after.getVersion());
        Thread.sleep(300);
        System.out.println("\nItem " + ITEM_ID + " set back to Available at station " + HOME_STATION);

        for (EnhancedClient client : clients) {
            client.disconnect();
        }
        System.exit(0);
    }

    /** Sends GET_ALL_EQUIPMENT and returns item 101. Prints the whole table when asked. */
    @SuppressWarnings("unchecked")
    private static Equipment readItem(EnhancedClient client, boolean printTable) throws Exception {
        MessageEnvelope reply = client.sendRequestSync(MessageType.GET_ALL_EQUIPMENT, null, 5);
        if (!reply.isOk()) {
            throw new IllegalStateException("GET_ALL_EQUIPMENT failed: " + reply.getStatus() + " " + reply.getErrorMessage());
        }
        List<Equipment> items = (List<Equipment>) reply.getPayload();
        if (printTable) {
            System.out.println("\nREAD: GET_ALL_EQUIPMENT returned " + items.size() + " items:");
            for (Equipment e : items) {
                System.out.println("  " + e.getEquipmentId() + " | " + e.getType() + " | " + e.getStatus()
                        + " | station " + e.getCurrentStationId() + " | version " + e.getVersion());
            }
        }
        for (Equipment e : items) {
            if (e.getEquipmentId() == ITEM_ID) {
                return e;
            }
        }
        throw new IllegalStateException("Item " + ITEM_ID + " is not in the table");
    }

    private static MessageEnvelope update(EnhancedClient client, EquipmentStatus status, int station, int version)
            throws Exception {
        return client.sendRequestSync(MessageType.UPDATE_EQUIPMENT,
                new UpdateEquipmentRequest(ITEM_ID, status, station, version), 5);
    }
}