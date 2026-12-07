package server.control;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import server.dao.EquipmentDAO;

import java.sql.SQLException;
import java.util.List;

public class ResourceController {

    private final EquipmentDAO dao;          // the controller keeps the DAO here

    public ResourceController(EquipmentDAO dao) {
        this.dao = dao;                      // whoever creates the controller hands it the DAO
    }

    public List<Equipment> getAllEquipment() throws SQLException {
        return dao.findAll();
    }

    public boolean updateEquipment(int equipmentId, EquipmentStatus newStatus, int stationId, int expectedVersion) throws SQLException {
        return dao.updateIfVersionMatches(equipmentId, newStatus, stationId, expectedVersion);
    }

    public Equipment getEquipment(int equipmentId) throws SQLException {
        return dao.findById(equipmentId);
    }
}