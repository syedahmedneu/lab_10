package com.mycompany.lab_10.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.lab_10.dao.memory.SampleData;
import com.mycompany.lab_10.model.EnterpriseType;
import com.mycompany.lab_10.support.World;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link AuthService}.
 *
 * @author syedahmed
 * @version 1.0
 */
class AuthServiceTest {

    private final World w = new World();
    private final long riverside = w.riversideReceptionist.enterpriseId();

    @Test
    void validCredentialsSignIn() {
        assertEquals(w.riversideReceptionist.id(),
                w.services.auth.login(riverside, SampleData.RECEPTIONIST_EMAIL, SampleData.PASSWORD).id());
    }

    @Test
    void emailIsTrimmedAndCaseInsensitive() {
        assertEquals(w.riversideReceptionist.id(),
                w.services.auth.login(riverside, "  CLAIRE.Bennett@riversideclinic.org ", SampleData.PASSWORD).id());
    }

    @Test
    void wrongPasswordIsRefused() {
        assertThrows(BusinessRuleException.class,
                () -> w.services.auth.login(riverside, SampleData.RECEPTIONIST_EMAIL, "nope"));
    }

    @Test
    void accountCannotSignInToAnotherEnterprise() {
        assertThrows(BusinessRuleException.class,
                () -> w.services.auth.login(riverside + 1, SampleData.RECEPTIONIST_EMAIL, SampleData.PASSWORD));
    }

    @Test
    void failureMessageDoesNotRevealWhichPartWasWrong() {
        String badPassword = assertThrows(BusinessRuleException.class,
                () -> w.services.auth.login(riverside, SampleData.RECEPTIONIST_EMAIL, "nope")).getMessage();
        String badEmail = assertThrows(BusinessRuleException.class,
                () -> w.services.auth.login(riverside, "ghost@nowhere.org", "nope")).getMessage();
        assertEquals(badPassword, badEmail);
    }

    @Test
    void deactivatedAccountIsRefused() {
        var sam = w.user("sam.whitlock@northgatephysio.org");
        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> w.services.auth.login(sam.enterpriseId(), sam.email(), SampleData.PASSWORD));
        assertTrue(e.getMessage().contains("deactivated"));
    }

    @Test
    void blankInputIsRefused() {
        assertThrows(BusinessRuleException.class, () -> w.services.auth.login(riverside, " ", "x"));
        assertThrows(BusinessRuleException.class, () -> w.services.auth.login(riverside, "a@b.org", ""));
    }

    @Test
    void enterpriseListHasAgencyAndClinics() {
        var all = w.services.auth.enterprises();
        assertEquals(4, all.size());
        assertEquals(1, all.stream().filter(e -> e.type() == EnterpriseType.AGENCY).count());
    }
}
