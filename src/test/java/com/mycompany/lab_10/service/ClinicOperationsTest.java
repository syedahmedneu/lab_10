package com.mycompany.lab_10.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.lab_10.dao.memory.SampleData;
import com.mycompany.lab_10.model.Equipment;
import com.mycompany.lab_10.model.EquipmentReport;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.support.World;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Tests for patients, equipment faults and account management.
 *
 * @author syedahmed
 * @version 1.0
 */
class ClinicOperationsTest {

    private final World w = new World();

    private Equipment northgateEquipment() {
        return w.services.equipment.inventory(w.northgateAdmin.enterpriseId()).stream()
                .filter(e -> !e.faulty()).findFirst().orElseThrow();
    }

    // patients

    @Test
    void receptionistRegistersPatientForOwnClinicOnly() {
        var p = w.services.patients.register(w.riversideReceptionist, "Jo Bloggs", LocalDate.of(1990, 1, 1),
                "0412 345 678", "");
        assertEquals(w.riversideReceptionist.enterpriseId(), p.clinicId());
        assertTrue(w.services.patients.list(w.riversideReceptionist).stream().anyMatch(x -> x.id() == p.id()));
        assertFalse(w.services.patients.list(w.northgateReceptionist).stream().anyMatch(x -> x.id() == p.id()));
    }

    @Test
    void patientDetailsAreValidated() {
        var s = w.services.patients;
        var r = w.riversideReceptionist;
        assertThrows(BusinessRuleException.class, () -> s.register(r, "J", LocalDate.of(1990, 1, 1), "0412345678", ""));
        assertThrows(BusinessRuleException.class, () -> s.register(r, "Jo Bloggs", LocalDate.of(2030, 1, 1), "0412345678", ""));
        assertThrows(BusinessRuleException.class, () -> s.register(r, "Jo Bloggs", LocalDate.of(1990, 1, 1), "12", ""));
        assertThrows(BusinessRuleException.class, () -> s.register(w.practitioner, "Jo Bloggs", LocalDate.of(1990, 1, 1), "0412345678", ""));
    }

    @Test
    void practitionersCannotListPatients() {
        assertThrows(BusinessRuleException.class, () -> w.services.patients.list(w.practitioner));
    }

    // equipment

    @Test
    void reportedFaultBlocksEquipmentAndNotifiesClinicAdmin() {
        Equipment eq = northgateEquipment();
        assertTrue(w.services.equipment.isUsable(eq.id()));
        w.services.equipment.reportFault(w.practitioner, eq.id(), "Cable frayed near connector");
        assertFalse(w.services.equipment.isUsable(eq.id()));
        assertTrue(w.services.notifications.unread(w.northgateAdmin).stream()
                .anyMatch(n -> n.title().equals("New fault report")));
    }

    @Test
    void resolvingRestoresEquipmentAndOnlyOwningAdminMayResolve() {
        Equipment eq = northgateEquipment();
        EquipmentReport r = w.services.equipment.reportFault(w.practitioner, eq.id(), "Display flickers");
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.resolve(w.riversideAdmin, r.id()));
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.resolve(w.northgateReceptionist, r.id()));
        w.services.equipment.resolve(w.northgateAdmin, r.id());
        assertTrue(w.services.equipment.isUsable(eq.id()));
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.resolve(w.northgateAdmin, r.id()));
        assertTrue(w.services.notifications.unread(w.practitioner).stream()
                .anyMatch(n -> n.title().equals("Equipment fault resolved")));
    }

    @Test
    void equipmentStaysFaultyWhileAnotherFaultIsOpen() {
        Equipment eq = northgateEquipment();
        EquipmentReport first = w.services.equipment.reportFault(w.practitioner, eq.id(), "Display flickers");
        w.services.equipment.reportFault(w.otherPractitioner, eq.id(), "Probe is cracked");
        w.services.equipment.resolve(w.northgateAdmin, first.id());
        assertFalse(w.services.equipment.isUsable(eq.id()));
    }

    @Test
    void faultReportsNeedAPractitionerAndADescription() {
        Equipment eq = northgateEquipment();
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.reportFault(w.northgateAdmin, eq.id(), "Broken thing"));
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.reportFault(w.practitioner, eq.id(), "bad"));
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.reportFault(w.practitioner, 9999, "Broken thing"));
    }

    @Test
    void clinicAdminAddsEquipmentWithUniqueTags() {
        Equipment e = w.services.equipment.add(w.northgateAdmin, "EQ-900", "Laser", "Room 3");
        assertEquals(w.northgateAdmin.enterpriseId(), e.clinicId());
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.add(w.northgateAdmin, "eq-900", "Laser", ""));
        assertThrows(BusinessRuleException.class, () -> w.services.equipment.add(w.riversideReceptionist, "EQ-901", "Laser", ""));
        // another clinic may reuse the tag
        assertEquals("EQ-900", w.services.equipment.add(w.riversideAdmin, "EQ-900", "Laser", "").tag());
    }

    // accounts

    @Test
    void agencyAdminOnboardsPractitionerWhoCanSignIn() {
        User p = w.services.accounts.onboardPractitioner(w.agencyAdmin, "Dr. New Person", "Cardiology",
                "new.person@carelink.org", "longenough1");
        assertEquals(Role.PRACTITIONER, p.role());
        assertEquals(w.agencyAdmin.enterpriseId(), p.enterpriseId());
        assertEquals(p.id(), w.services.auth.login(p.enterpriseId(), "new.person@carelink.org", "longenough1").id());
        assertFalse(p.passwordHash().contains("longenough1"));
    }

    @Test
    void onboardingClinicCreatesClinicAndAdmin() {
        var clinic = w.services.accounts.onboardClinic(w.agencyAdmin, "Lakeside Physio", "1 Lake Rd", "Lee Admin",
                "lee@lakeside.org", "longenough1");
        User admin = w.user("lee@lakeside.org");
        assertEquals(Role.CLINIC_ADMIN, admin.role());
        assertEquals(clinic.id(), admin.enterpriseId());
        assertEquals(5, w.services.auth.enterprises().size());
    }

    @Test
    void accountInputIsValidated() {
        var a = w.services.accounts;
        assertThrows(BusinessRuleException.class, () -> a.addReceptionist(w.northgateAdmin, "Dup", SampleData.RECEPTIONIST_EMAIL, "longenough1"));
        assertThrows(BusinessRuleException.class, () -> a.addReceptionist(w.northgateAdmin, "Short Pw", "x@y.org", "short"));
        assertThrows(BusinessRuleException.class, () -> a.addReceptionist(w.northgateAdmin, "Bad Mail", "not-an-email", "longenough1"));
        assertThrows(BusinessRuleException.class, () -> a.addReceptionist(w.riversideReceptionist, "Nope Role", "n@y.org", "longenough1"));
        assertThrows(BusinessRuleException.class, () -> a.onboardPractitioner(w.northgateAdmin, "Not Allowed", "GP", "q@y.org", "longenough1"));
    }

    @Test
    void clinicAdminManagesOnlyOwnReceptionists() {
        var a = w.services.accounts;
        User mine = a.addReceptionist(w.northgateAdmin, "Pat New", "pat.new@northgatephysio.org", "longenough1");
        a.setReceptionistActive(w.northgateAdmin, mine.id(), false);
        assertFalse(w.repos.users().findById(mine.id()).orElseThrow().active());
        assertThrows(BusinessRuleException.class, () -> w.services.auth.login(mine.enterpriseId(), mine.email(), "longenough1"));
        assertThrows(BusinessRuleException.class, () -> a.setReceptionistActive(w.riversideAdmin, mine.id(), true));
        assertTrue(a.receptionists(w.northgateAdmin).stream().anyMatch(u -> u.id() == mine.id()));
        assertFalse(a.receptionists(w.riversideAdmin).stream().anyMatch(u -> u.id() == mine.id()));
    }

    // notifications

    @Test
    void notificationsCanBeMarkedRead() {
        assertFalse(w.services.notifications.unread(w.riversideReceptionist).isEmpty());
        w.services.notifications.markAllRead(w.riversideReceptionist);
        assertTrue(w.services.notifications.unread(w.riversideReceptionist).isEmpty());
        assertFalse(w.services.notifications.unread(w.northgateReceptionist).isEmpty());
    }
}
