package com.mycompany.lab_10.model;

import com.mycompany.lab_10.service.BusinessRuleException;
import java.math.BigDecimal;

/**
 * Cash payment: the amount received must cover the fee.
 *
 * @author syedahmed
 * @version 1.0
 */
public class CashPayment implements PaymentMethod {

    private final BigDecimal received;

    /**
     * @param received cash handed over
     */
    public CashPayment(BigDecimal received) {
        this.received = received;
    }

    @Override
    public PaymentKind kind() {
        return PaymentKind.CASH;
    }

    @Override
    public void validate(BigDecimal fee) {
        if (received == null || received.compareTo(fee) < 0) {
            throw new BusinessRuleException("Cash received must cover the fee of $" + fee.setScale(2) + ".");
        }
    }

    @Override
    public BigDecimal patientShare(BigDecimal fee) {
        return fee;
    }

    @Override
    public String reference() {
        BigDecimal change = received == null ? BigDecimal.ZERO : received;
        return "Cash received $" + change.setScale(2);
    }
}
