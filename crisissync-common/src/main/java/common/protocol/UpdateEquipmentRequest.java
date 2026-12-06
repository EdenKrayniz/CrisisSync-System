package common.protocol;

import common.entity.EquipmentStatus;

import java.io.Serializable;

/**
 * The payload of an UPDATE_EQUIPMENT request: what the dispatcher wants to change,
 * and the version of the item that the dispatcher saw (for optimistic locking).
 */
public record UpdateEquipmentRequest(
        int equipmentId,
        EquipmentStatus newStatus,
        int stationId,
        int expectedVersion
) implements Serializable {
}
