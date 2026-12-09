package com.mycompany.lab_10.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.PaymentKind;
import com.mycompany.lab_10.support.World;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ReportService}.
 *
 * @author syedahmed
 * @version 1.0
 */
class ReportServiceTest {

    private final World w = new World();
    private final LocalDate from = LocalDate.of(2026, 3, 1);
    private final LocalDate to = LocalDate.of(2026, 3, 31);

    @Test
    void utilisationHasOneRowPerPractitionerWithSaneCounts() {
        var rows = w.services.reports.practitionerUtilisation(w.agencyAdmin, from, to);
        assertEquals(4, rows.size());
        for (var r : rows) {
            assertTrue(r.published() > 0);
            assertTrue(r.utilisation() >= 0);
            assertTrue(r.booked() + r.completed() + r.noShow() <= r.published());
        }
    }

    @Test
    void reportsAreAgencyAdminOnly() {
        assertThrows(BusinessRuleException.class, () -> w.services.reports.practitionerUtilisation(w.northgateAdmin, from, to));
        assertThrows(BusinessRuleException.class, () -> w.services.reports.clinicSummary(w.riversideReceptionist, from, to));
    }

    @Test
    void revenueByMethodCoversOnlyTheAdminsOwnClinic() {
        var byMethod = w.services.reports.revenueByMethod(w.northgateAdmin, from, to);
        BigDecimal reported = byMethod.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = w.repos.appointments().findByClinic(w.northgateAdmin.enterpriseId()).stream()
                .filter(a -> a.status() != AppointmentStatus.CANCELLED)
                .map(a -> w.repos.payments().findByAppointment(a.id()).orElseThrow().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertTrue(expected.signum() > 0);
        assertEquals(0, expected.compareTo(reported));
        assertEquals(PaymentKind.values().length, byMethod.size());
        assertThrows(BusinessRuleException.class, () -> w.services.reports.revenueByMethod(w.agencyAdmin, from, to));
    }

    @Test
    void csvQuotesFieldsThatNeedIt() {
        String csv = ReportService.toCsv(new String[] {"Name", "Note"},
                List.<String[]>of(new String[] {"Dr. A", "says \"hi\", twice"}, new String[] {"B", "plain"}));
        String[] lines = csv.strip().split("\\R");
        assertEquals("Name,Note", lines[0]);
        assertEquals("Dr. A,\"says \"\"hi\"\", twice\"", lines[1]);
        assertEquals("B,plain", lines[2]);
        assertFalse(csv.isBlank());
    }
}
