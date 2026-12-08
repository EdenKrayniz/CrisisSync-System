package server.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Locking experiments for #20: the evidence quoted in ARCHITECTURE.md. Not part of the JAR.
 * Run it from IntelliJ with MySQL running and DB_PASSWORD set in the run configuration,
 * the same as EquipmentDAOManualCheck.
 *
 * Each connection plays one Dispatcher. Items used: 101 and 102 (Available), 103 (OutOfService).
 * Before each experiment and at the end, 101 and 102 are put back to Available, version 1.
 */
public class LockingExperiments {

    private static final DatabaseConnector DB = new DatabaseConnector();
    private static final ExecutorService POOL = Executors.newCachedThreadPool();
    private static final String RESERVE =
            "UPDATE Equipment SET status = 'Reserved', version = version + 1 "
            + "WHERE equipment_id = ? AND status = 'Available'";

    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) throws Exception {
        try {
            reset();
            allOrNothing();
            reset();
            selectThenUpdate();
            reset();
            oppositeOrder();
            reset();
            sameOrder();
            reset();
            shortTimeout();
        } finally {
            reset();
            POOL.shutdownNow();
        }
        System.out.println();
        System.out.println("=== " + passed + " of " + total + " experiments behaved as expected ===");
    }

    // 1. A package is reserved all or nothing: no half package can stay reserved.
    private static void allOrNothing() throws Exception {
        section("1. All or nothing: one package = 101 (Available) + 103 (OutOfService)");
        try (Connection a = open()) {
            int r101 = reserve(a, 101);
            log("A reserves 101 -> " + r101 + " row(s)");
            int r103 = reserve(a, 103);
            log("A reserves 103 -> " + r103 + " row(s)  (103 is OutOfService, not Available)");
            if (r101 == 1 && r103 == 1) {
                a.commit();
            } else {
                a.rollback();
                log("A: one item failed -> ROLLBACK of the whole package");
            }
        }
        String s101 = status(101);
        log("In MySQL now: 101 = " + s101 + ", 103 = " + status(103));
        verdict(s101.startsWith("Available"), "no half package: 101 is Available again");
    }

    // 2. Why one conditional UPDATE and not SELECT then UPDATE (MySQL default REPEATABLE READ).
    private static void selectThenUpdate() throws Exception {
        section("2. SELECT then UPDATE vs one conditional UPDATE (REPEATABLE READ)");
        try (Connection a = open(); Connection b = DB.openConnection()) {
            a.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            log("A: SELECT 101 -> " + read(a, 101));
            try (PreparedStatement ps = b.prepareStatement(RESERVE)) {
                ps.setInt(1, 101);
                log("B reserves 101 and commits -> " + ps.executeUpdate() + " row(s)");
            }
            String again = read(a, 101);
            log("A: SELECT 101 again -> " + again + "  (A still sees its old snapshot)");
            int rows = reserve(a, 101);
            log("A: UPDATE ... WHERE status = 'Available' -> " + rows + " row(s)  (the UPDATE sees the committed row)");
            a.rollback();
            verdict(again.startsWith("Available") && rows == 0,
                    "a SELECT can show stale data; the conditional UPDATE cannot be fooled");
        }
    }

    // 3. Opposite lock order: a real deadlock, detected at once by MySQL.
    private static void oppositeOrder() throws Exception {
        section("3. Opposite order: A locks 101 then 102, B locks 102 then 101");
        try (Connection a = open(); Connection b = open()) {
            log("A locks 101 -> " + reserve(a, 101) + " row(s)");
            log("B locks 102 -> " + reserve(b, 102) + " row(s)");
            Future<String> aWaits = POOL.submit(() -> attempt(a, 102));
            Thread.sleep(500);
            log("A asks for 102 and waits for B ...");
            String bResult = attempt(b, 101);
            log("B asks for 101 -> " + bResult);
            String aResult = aWaits.get(20, TimeUnit.SECONDS);
            log("A's request for 102 -> " + aResult);
            a.rollback();
            b.rollback();
            verdict(bResult.contains("1213") || aResult.contains("1213"),
                    "deadlock 1213: MySQL found the cycle and rolled back one of the two");
        }
    }

    // 4. Same ascending order: no cycle, so no deadlock; the second one waits in line.
    private static void sameOrder() throws Exception {
        section("4. Same ascending order: both start with 101");
        try (Connection a = open(); Connection b = open()) {
            log("A locks 101 -> " + reserve(a, 101) + " row(s)");
            Future<String> bWaits = POOL.submit(() -> attempt(b, 101));
            Thread.sleep(500);
            log("B asks for 101 and waits in line ...");
            log("A locks 102 -> " + reserve(a, 102) + " row(s)");
            a.commit();
            log("A commits its whole package");
            String bResult = bWaits.get(20, TimeUnit.SECONDS);
            log("B's request for 101 -> " + bResult);
            b.rollback();
            verdict(bResult.startsWith("0 row"),
                    "no deadlock: B waited, then found 101 already Reserved -> \"no longer available\"");
        }
    }

    // 5. A short lock wait timeout, and why rollback() must run after it.
    private static void shortTimeout() throws Exception {
        section("5. Lock wait timeout of 3 s (instead of the default 50 s)");
        try (Connection a = open(); Connection b = open(); Connection c = open()) {
            setLockTimeout(b, 3);
            setLockTimeout(c, 1);
            log("A locks 101 and keeps its transaction open -> " + reserve(a, 101) + " row(s)");
            log("B locks 102 -> " + reserve(b, 102) + " row(s)");
            String bResult = attempt(b, 101);
            log("B asks for 101 -> " + bResult);
            String cFirst = attempt(c, 102);
            log("C asks for 102 after B's timeout -> " + cFirst + "  (B still holds 102)");
            b.rollback();
            log("B calls rollback()");
            String cAgain = attempt(c, 102);
            log("C asks for 102 again -> " + cAgain);
            c.rollback();
            a.rollback();
            verdict(bResult.contains("1205") && cFirst.contains("1205") && cAgain.startsWith("1 row"),
                    "the timeout cancels only the last statement; the lock is released only by rollback()");
        }
    }

    // ---------- helpers ----------

    private static Connection open() throws SQLException {
        Connection c = DB.openConnection();
        c.setAutoCommit(false);
        return c;
    }

    private static int reserve(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(RESERVE)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /** Runs the reservation and reports the rows or the MySQL error code, with the time it took. */
    private static String attempt(Connection c, int id) {
        long start = System.nanoTime();
        try {
            int rows = reserve(c, id);
            return rows + " row(s) after " + millis(start) + " ms";
        } catch (SQLException e) {
            return "ERROR " + e.getErrorCode() + " after " + millis(start) + " ms (" + e.getMessage() + ")";
        }
    }

    private static String read(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT status, version FROM Equipment WHERE equipment_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) + " v" + rs.getInt(2) : "missing";
            }
        }
    }

    private static String status(int id) throws SQLException {
        try (Connection c = DB.openConnection()) {
            return read(c, id);
        }
    }

    private static void setLockTimeout(Connection c, int seconds) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("SET SESSION innodb_lock_wait_timeout = " + seconds);
        }
    }

    private static void reset() throws SQLException {
        try (Connection c = DB.openConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("UPDATE Equipment SET status = 'Available', version = 1 WHERE equipment_id IN (101, 102)");
            s.executeUpdate("UPDATE Equipment SET status = 'OutOfService', version = 1 WHERE equipment_id = 103");
        }
    }

    private static long millis(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    private static void log(String line) {
        System.out.println("  " + line);
    }

    private static void verdict(boolean ok, String meaning) {
        total++;
        if (ok) {
            passed++;
        }
        System.out.println("  => " + (ok ? "PASS" : "UNEXPECTED") + ": " + meaning);
    }
}
