package com.mycompany.lab_10.model;

import java.math.BigDecimal;

/**
 * Strategy for validating a payment and working out what the patient pays at the counter.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface PaymentMethod {

    /** @return the kind of payment */
    PaymentKind kind();

    /**
     * Checks the payment details.
     *
     * @param fee session fee
     * @throws com.mycompany.lab_10.service.BusinessRuleException if the details are not acceptable
     */
    void validate(BigDecimal fee);

    /**
     * @param fee session fee
     * @return the amount collected from the patient (insurance covers the rest)
     */
    BigDecimal patientShare(BigDecimal fee);

    /** @return masked reference stored with the payment */
    String reference();
}
