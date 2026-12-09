package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Equipment;
import com.mycompany.lab_10.model.EquipmentReport;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Equipment inventory and fault reporting. A fault blocks the equipment until the Clinic Admin resolves it.
 *
 * @author syedahmed
 * @version 1.0
 */
public class EquipmentService {

    private final Repositories repos;
    private final Clock clock;
    private final NotificationService notifications;

    /**
     * @param repos         data access
     * @param clock         time source
     * @param notifications notification sender
     */
    public EquipmentService(Repositories repos, Clock clock, NotificationService notifications) {
        this.repos = repos;
        this.clock = clock;
        this.notifications = notifications;
    }

    private static void requireAdmin(User actor) {
        if (actor == null || actor.role() != Role.CLINIC_ADMIN) {
            throw new BusinessRuleException("Only a Clinic Admin can manage equipment.");
        }
    }

    /**
     * @param clinicId clinic
     * @return the clinic's equipment
     */
    public List<Equipment> inventory(long clinicId) {
        return repos.equipment().findByClinic(clinicId);
    }

    /**
     * @param equipmentId equipment
     * @return false while the equipment has an open fault
     */
    public boolean isUsable(long equipmentId) {
        return repos.equipment().findById(equipmentId).map(e -> !e.faulty()).orElse(false);
    }

    /**
     * Adds equipment to the admin's own clinic.
     *
     * @param actor    signed-in Clinic Admin
     * @param tag      unique asset tag
     * @param name     equipment name
     * @param location room or area
     * @return the saved equipment
     */
    public Equipment add(User actor, String tag, String name, String location) {
        requireAdmin(actor);
        if (tag == null || tag.isBlank() || name == null || name.isBlank()) {
            throw new BusinessRuleException("Enter an asset tag and a name.");
        }
        if (repos.equipment().findByClinic(actor.enterpriseId()).stream()
                .anyMatch(e -> e.tag().equalsIgnoreCase(tag.trim()))) {
            throw new BusinessRuleException("Asset tag " + tag.trim() + " already exists.");
        }
        return repos.equipment().insert(new Equipment(0, actor.enterpriseId(), tag.trim(), name.trim(),
                location == null ? "" : location.trim(), false));
    }

    /**
     * Reports a fault, marks the equipment faulty and notifies the clinic's admin.
     *
     * @param actor       signed-in practitioner
     * @param equipmentId equipment at a partner clinic
     * @param description what is wrong
     * @return the saved report
     */
    public EquipmentReport reportFault(User actor, long equipmentId, String description) {
        if (actor == null || actor.role() != Role.PRACTITIONER) {
            throw new BusinessRuleException("Only a practitioner can report equipment faults.");
        }
        if (description == null || description.trim().length() < 5) {
            throw new BusinessRuleException("Describe the fault in a few words.");
        }
        Equipment eq = repos.equipment().findById(equipmentId)
                .orElseThrow(() -> new BusinessRuleException("Equipment not found."));
        EquipmentReport report = repos.unitOfWork().run(() -> {
            repos.equipment().update(eq.withFaulty(true));
            return repos.reports().insert(new EquipmentReport(0, eq.id(), eq.clinicId(), actor.id(),
                    description.trim(), LocalDateTime.now(clock), false));
        });
        notifications.toRole(eq.clinicId(), Role.CLINIC_ADMIN, "New fault report",
                actor.name() + " reported " + eq.name() + " #" + eq.tag() + ".", true);
        return report;
    }

    /**
     * Resolves a fault. The equipment becomes usable again once no other fault on it is open.
     *
     * @param actor    signed-in Clinic Admin of the owning clinic
     * @param reportId report to resolve
     */
    public void resolve(User actor, long reportId) {
        requireAdmin(actor);
        EquipmentReport r = repos.reports().findById(reportId).filter(x -> x.clinicId() == actor.enterpriseId())
                .orElseThrow(() -> new BusinessRuleException("Fault report not found."));
        if (r.resolved()) {
            throw new BusinessRuleException("This fault is already resolved.");
        }
        repos.unitOfWork().run(() -> {
            repos.reports().update(r.resolve());
            boolean stillOpen = repos.reports().findByClinic(r.clinicId()).stream()
                    .anyMatch(x -> x.equipmentId() == r.equipmentId() && !x.resolved() && x.id() != r.id());
            if (!stillOpen) {
                repos.equipment().findById(r.equipmentId()).ifPresent(e -> repos.equipment().update(e.withFaulty(false)));
            }
            return null;
        });
        notifications.toUser(r.practitionerId(), "Equipment fault resolved",
                repos.equipment().findById(r.equipmentId()).map(Equipment::name).orElse("Equipment")
                        + " has been repaired.", false);
    }

    /**
     * @param actor signed-in Clinic Admin
     * @return fault reports for the admin's own clinic, newest first
     */
    public List<EquipmentReport> clinicReports(User actor) {
        requireAdmin(actor);
        return repos.reports().findByClinic(actor.enterpriseId());
    }

    /**
     * @param actor signed-in practitioner
     * @return the practitioner's own reports, newest first
     */
    public List<EquipmentReport> myReports(User actor) {
        return repos.reports().findByPractitioner(actor.id());
    }

    /**
     * @param equipmentId equipment
     * @return the equipment if it exists
     */
    public Equipment get(long equipmentId) {
        return repos.equipment().findById(equipmentId)
                .orElseThrow(() -> new BusinessRuleException("Equipment not found."));
    }
}
