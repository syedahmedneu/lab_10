package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.Equipment;
import com.mycompany.lab_10.model.EquipmentReport;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import java.util.List;

/**
 * Equipment inventory and fault resolution for a Clinic Admin.
 *
 * @author syedahmed
 * @version 1.0
 */
public class EquipmentController {

    private final Services services;
    private final User user;

    /**
     * @param services services
     * @param user     signed-in Clinic Admin
     */
    public EquipmentController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return inventory rows {tag, name, location, status} */
    public TableData inventory() {
        List<Equipment> list = services.equipment.inventory(user.enterpriseId());
        Object[][] rows = list.stream().map(e -> new Object[] {e.tag(), e.name(), e.location(),
            e.faulty() ? "Faulty" : "Operational"}).toArray(Object[][]::new);
        return new TableData(rows, list.stream().mapToLong(Equipment::id).toArray());
    }

    /** @return fault rows {equipment • location, reported by, status, action} */
    public TableData faults() {
        List<EquipmentReport> list = services.equipment.clinicReports(user);
        Object[][] rows = list.stream().map(r -> {
            Equipment e = services.equipment.get(r.equipmentId());
            String by = services.repositories.users().findById(r.practitionerId()).map(User::name).orElse("");
            return new Object[] {e.name() + " #" + e.tag() + " • " + r.description(), by,
                r.resolved() ? "Resolved" : "Under Repair", r.resolved() ? null : "Resolve"};
        }).toArray(Object[][]::new);
        return new TableData(rows, list.stream().mapToLong(EquipmentReport::id).toArray());
    }

    /** Resolves a fault report by id. */
    public void resolve(long reportId) {
        services.equipment.resolve(user, reportId);
    }

    /** Adds equipment. */
    public void add(String tag, String name, String location) {
        services.equipment.add(user, tag, name, location);
    }

    /** @return {operational, total} equipment counts */
    public int[] counts() {
        List<Equipment> list = services.equipment.inventory(user.enterpriseId());
        return new int[] {(int) list.stream().filter(e -> !e.faulty()).count(), list.size()};
    }
}
