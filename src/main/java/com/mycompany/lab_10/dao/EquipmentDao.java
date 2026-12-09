package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Equipment;
import java.util.List;
import java.util.Optional;

/**
 * Data access for clinic equipment.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface EquipmentDao {
    /** @param e equipment without id @return saved equipment */
    Equipment insert(Equipment e);

    /** @param e changed equipment */
    void update(Equipment e);

    /** @param id key @return the equipment if present */
    Optional<Equipment> findById(long id);

    /** @param clinicId clinic @return that clinic's equipment */
    List<Equipment> findByClinic(long clinicId);
}
