package com.mycompany.lab_10.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mycompany.lab_10.service.BusinessRuleException;
import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for the payment strategies.
 *
 * @author syedahmed
 * @version 1.0
 */
class PaymentMethodTest {

    private static final YearMonth NOW = YearMonth.of(2026, 3);
    private static final BigDecimal FEE = new BigDecimal("85.00");

    @Test
    void validCardIsAccepted() {
        CardPayment card = new CardPayment("4242 4242 4242 4242", NOW.plusYears(1), NOW);
        assertDoesNotThrow(() -> card.validate(FEE));
        assertEquals(PaymentKind.CARD, card.kind());
        assertEquals("**** 4242", card.reference());
        assertEquals(FEE, card.patientShare(FEE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234 5678 9012 3456", "4242", "abcd efgh ijkl mnop", ""})
    void badCardNumbersAreRejected(String number) {
        assertThrows(BusinessRuleException.class,
                () -> new CardPayment(number, NOW.plusYears(1), NOW).validate(FEE));
    }

    @Test
    void expiredCardIsRejectedButThisMonthIsFine() {
        assertThrows(BusinessRuleException.class,
                () -> new CardPayment("4242424242424242", NOW.minusMonths(1), NOW).validate(FEE));
        assertDoesNotThrow(() -> new CardPayment("4242424242424242", NOW, NOW).validate(FEE));
    }

    @Test
    void insuranceNeedsAnIdAndSensibleCover() {
        assertThrows(BusinessRuleException.class, () -> new InsurancePayment(" ", 80).validate(FEE));
        assertThrows(BusinessRuleException.class, () -> new InsurancePayment("INS-1", 101).validate(FEE));
        assertThrows(BusinessRuleException.class, () -> new InsurancePayment("INS-1", -1).validate(FEE));
        assertDoesNotThrow(() -> new InsurancePayment("INS-1", 100).validate(FEE));
    }

    @Test
    void insuranceShareIsTheUncoveredPart() {
        assertEquals(new BigDecimal("20.00"), new InsurancePayment("INS-1", 80).patientShare(new BigDecimal("100")));
        assertEquals(new BigDecimal("17.00"), new InsurancePayment("INS-1", 80).patientShare(FEE));
        assertEquals(new BigDecimal("0.00"), new InsurancePayment("INS-1", 100).patientShare(FEE));
    }

    @Test
    void cashMustCoverTheFee() {
        assertThrows(BusinessRuleException.class, () -> new CashPayment(new BigDecimal("84.99")).validate(FEE));
        assertThrows(BusinessRuleException.class, () -> new CashPayment(null).validate(FEE));
        assertDoesNotThrow(() -> new CashPayment(FEE).validate(FEE));
        assertDoesNotThrow(() -> new CashPayment(new BigDecimal("100")).validate(FEE));
    }
}
