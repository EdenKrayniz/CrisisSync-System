package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.entity.EquipmentType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The only class in the prototype that reads and writes the Equipment table.
 * It gets its connections from DatabaseConnector, and every query uses a PreparedStatement.
 */
public class EquipmentDAO {

    private static final String COLUMNS =
            "equipment_id, equipment_type, status, current_station_id, "
            + "engine_hours, last_status_update, version";

    private static final String SELECT_ALL =
            "SELECT " + COLUMNS + " FROM Equipment ORDER BY equipment_id";

    private static final String SELECT_BY_ID =
            "SELECT " + COLUMNS + " FROM Equipment WHERE equipment_id = ?";

    private static final String INSERT =
            "INSERT INTO Equipment (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?)";

    // Optimistic locking: the row changes only if its version is still the one the client saw.
    // Reserving also needs the item to be Available right now (assignment part B, section 4),
    // so a faulty (OutOfService) or already Reserved item cannot be reserved.
    // Other updates (release, report fault, return to service) only check the version.
    private static final String UPDATE_IF_VERSION_MATCHES =
            "UPDATE Equipment "
            + "SET status = ?, current_station_id = ?, last_status_update = NOW(), version = version + 1 "
            + "WHERE equipment_id = ? AND version = ? "
            + "AND (? <> 'Reserved' OR status = 'Available')";

    private final DatabaseConnector connector;

    public EquipmentDAO(DatabaseConnector connector) {
        this.connector = connector;
    }

    /** All the rows of the table, as Equipment objects. */
    public List<Equipment> findAll() throws SQLException {
        List<Equipment> result = new ArrayList<>();
        try (Connection conn = connector.openConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(toEquipment(rs));
            }
        }
        return result;
    }

    /** One row, or null if there is no item with this id. The server uses it to send the updated item. */
    public Equipment findById(int equipmentId) throws SQLException {
        try (Connection conn = connector.openConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toEquipment(rs) : null;
            }
        }
    }

    /** Adds a new item (used by the initial data loader in the full system). */
    public void insert(Equipment item) throws SQLException {
        try (Connection conn = connector.openConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setInt(1, item.getEquipmentId());
            ps.setString(2, item.getType().name());
            ps.setString(3, item.getStatus().name());
            ps.setInt(4, item.getCurrentStationId());
            ps.setInt(5, item.getEngineHours());
            ps.setTimestamp(6, Timestamp.valueOf(item.getLastStatusUpdate()));
            ps.setInt(7, item.getVersion());
            ps.executeUpdate();
        }
    }

    /**
     * Saves the new status and station of an item, only if nobody changed it since the client read it.
     * When the new status is Reserved, the item must also be Available right now.
     * Both checks are in the same UPDATE, so the check and the change happen as one atomic step.
     *
     * @param expectedVersion the version the client saw
     * @return true if the row was updated (1 row); false if another client changed it first,
     *         or if a reservation was asked for an item that is not Available (0 rows)
     */
    public boolean updateIfVersionMatches(int equipmentId, EquipmentStatus newStatus,
                                          int stationId, int expectedVersion) throws SQLException {
        try (Connection conn = connector.openConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_IF_VERSION_MATCHES)) {
            ps.setString(1, newStatus.name());
            ps.setInt(2, stationId);
            ps.setInt(3, equipmentId);
            ps.setInt(4, expectedVersion);
            ps.setString(5, newStatus.name());
            return ps.executeUpdate() == 1;
        }
    }

    /** Fills one Equipment "form" from the current row of the ResultSet. */
    private Equipment toEquipment(ResultSet rs) throws SQLException {
        return new Equipment(
                rs.getInt("equipment_id"),
                EquipmentType.valueOf(rs.getString("equipment_type")),
                EquipmentStatus.valueOf(rs.getString("status")),
                rs.getInt("current_station_id"),
                rs.getInt("engine_hours"),
                rs.getObject("last_status_update", LocalDateTime.class),
                rs.getInt("version"));
    }
}
