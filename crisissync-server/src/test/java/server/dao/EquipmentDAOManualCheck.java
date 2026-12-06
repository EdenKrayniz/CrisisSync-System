package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;

/**
 * Manual check for #11. Not part of the JAR.
 * Run it from IntelliJ with MySQL running and DB_PASSWORD set in the run configuration.
 * It shows optimistic locking: two clients read the same version, only the first update wins.
 * It also shows that an item that is not Available cannot be reserved, even with the right version.
 */
public class EquipmentDAOManualCheck {

    public static void main(String[] args) throws Exception {
        EquipmentDAO dao = new EquipmentDAO(new DatabaseConnector());

        System.out.println("All equipment:");
        for (Equipment e : dao.findAll()) {
            System.out.println("  " + e);
        }

        // Two clients read item 101 at the same moment: both see the same version.
        Equipment seenByA = dao.findById(101);
        Equipment seenByB = dao.findById(101);
        System.out.println("Both clients see: " + seenByA);

        boolean a = dao.updateIfVersionMatches(101, EquipmentStatus.Reserved, 2, seenByA.getVersion());
        System.out.println("Client A update:  " + a);   // true  -> OK

        boolean b = dao.updateIfVersionMatches(101, EquipmentStatus.Reserved, 3, seenByB.getVersion());
        System.out.println("Client B update:  " + b);   // false -> CONFLICT

        Equipment now = dao.findById(101);
        System.out.println("In MySQL now:     " + now);

        // Put item 101 back to Available at station 1, so the check can run again.
        dao.updateIfVersionMatches(101, EquipmentStatus.Available, 1, now.getVersion());
        System.out.println("Restored:         " + dao.findById(101));

        // Item 103 is OutOfService. Reserving it must fail even though the version is correct.
        Equipment faulty = dao.findById(103);
        System.out.println("Faulty item:      " + faulty);
        boolean c = dao.updateIfVersionMatches(103, EquipmentStatus.Reserved, 2, faulty.getVersion());
        System.out.println("Reserve faulty:   " + c);   // false -> not Available
        System.out.println("Still in MySQL:   " + dao.findById(103));   // same status, same version
    }
}
