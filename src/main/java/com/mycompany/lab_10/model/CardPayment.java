package com.mycompany.lab_10.model;

import com.mycompany.lab_10.service.BusinessRuleException;
import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Card payment: needs a 13 to 19 digit number that passes the Luhn check and an unexpired date.
 *
 * @author syedahmed
 * @version 1.0
 */
public class CardPayment implements PaymentMethod {

    private final String number;
    private final YearMonth expiry;
    private final YearMonth now;

    /**
     * @param number card number, spaces allowed
     * @param expiry expiry month
     * @param now    current month, injected for testing
     */
    public CardPayment(String number, YearMonth expiry, YearMonth now) {
        this.number = number == null ? "" : number.replaceAll("\\s+", "");
        this.expiry = expiry;
        this.now = now;
    }

    @Override
    public PaymentKind kind() {
        return PaymentKind.CARD;
    }

    @Override
    public void validate(BigDecimal fee) {
        if (!number.matches("\\d{13,19}") || !luhn(number)) {
            throw new BusinessRuleException("Enter a valid card number.");
        }
        if (expiry == null || expiry.isBefore(now)) {
            throw new BusinessRuleException("The card has expired.");
        }
    }

    @Override
    public BigDecimal patientShare(BigDecimal fee) {
        return fee;
    }

    @Override
    public String reference() {
        return "**** " + number.substring(Math.max(0, number.length() - 4));
    }

    private static boolean luhn(String digits) {
        int sum = 0;
        boolean dbl = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (dbl) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            dbl = !dbl;
        }
        return sum % 10 == 0;
    }
}
