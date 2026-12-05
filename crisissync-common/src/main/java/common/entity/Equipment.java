package common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * One row of the Equipment table (schema crisissync_proto).
 * Shared by the client and the server, and Serializable so that OCSF can send it over the network.
 */
public class Equipment implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int equipmentId;
    private final EquipmentType type;
    private EquipmentStatus status;
    private int currentStationId;
    private final int engineHours;
    private LocalDateTime lastStatusUpdate;
    private int version;

    public Equipment(int equipmentId, EquipmentType type, EquipmentStatus status,
                     int currentStationId, int engineHours,
                     LocalDateTime lastStatusUpdate, int version) {
        this.equipmentId = equipmentId;
        this.type = type;
        this.status = status;
        this.currentStationId = currentStationId;
        this.engineHours = engineHours;
        this.lastStatusUpdate = lastStatusUpdate;
        this.version = version;
    }

    public int getEquipmentId() { return equipmentId; }
    public EquipmentType getType() { return type; }
    public EquipmentStatus getStatus() { return status; }
    public int getCurrentStationId() { return currentStationId; }
    public int getEngineHours() { return engineHours; }
    public LocalDateTime getLastStatusUpdate() { return lastStatusUpdate; }
    public int getVersion() { return version; }

    // The dispatcher may change only the status and the station.
    public void setStatus(EquipmentStatus status) { this.status = status; }
    public void setCurrentStationId(int currentStationId) { this.currentStationId = currentStationId; }

    @Override
    public String toString() {
        return "Equipment{" + equipmentId + ", " + type + ", " + status
                + ", station " + currentStationId + ", version " + version + "}";
    }
}