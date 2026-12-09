package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.Equipment;
import com.mycompany.lab_10.model.EquipmentReport;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Practitioner's equipment fault report form.
 *
 * @author syedahmed
 * @version 1.0
 */
public class FaultController {

    private final Services services;
    private final User user;
    private final List<Enterprise> clinics;
    private List<Equipment> equipment = List.of();

    /**
     * @param services services
     * @param user     signed-in practitioner
     */
    public FaultController(Services services, User user) {
        this.services = services;
        this.user = user;
        this.clinics = services.accounts.clinics();
    }

    /** @return clinic names */
    public String[] clinicNames() {
        return clinics.stream().map(Enterprise::name).toArray(String[]::new);
    }

    /**
     * @param clinicIndex selected clinic
     * @return labels of that clinic's equipment that is currently usable
     */
    public String[] equipmentFor(int clinicIndex) {
        equipment = services.equipment.inventory(clinics.get(clinicIndex).id()).stream()
                .filter(e -> !e.faulty()).toList();
        return equipment.stream().map(e -> e.name() + " #" + e.tag() + " • " + e.location()).toArray(String[]::new);
    }

    /**
     * Submits a report.
     *
     * @param equipmentIndex selected equipment (from the last {@link #equipmentFor(int)})
     * @param description    what is wrong
     */
    public void submit(int equipmentIndex, String description) {
        if (equipmentIndex < 0 || equipmentIndex >= equipment.size()) {
            throw new com.mycompany.lab_10.service.BusinessRuleException("Choose the faulty equipment.");
        }
        services.equipment.reportFault(user, equipment.get(equipmentIndex).id(), description);
    }

    /** @return this practitioner's reports {code, equipment, clinic, reported, status} */
    public TableData myReports() {
        List<EquipmentReport> list = services.equipment.myReports(user);
        Object[][] rows = list.stream().map(r -> {
            Equipment e = services.equipment.get(r.equipmentId());
            String clinic = clinics.stream().filter(c -> c.id() == r.clinicId()).findFirst().map(Enterprise::name)
                    .orElse("");
            return new Object[] {r.code(), e.name() + " #" + e.tag(), clinic,
                r.reportedAt().format(DateTimeFormatter.ofPattern("MMM d")), r.resolved() ? "Resolved" : "Under Repair"};
        }).toArray(Object[][]::new);
        return new TableData(rows, list.stream().mapToLong(EquipmentReport::id).toArray());
    }
}
