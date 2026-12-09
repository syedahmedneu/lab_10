package com.mycompany.lab_10.model;

import com.mycompany.lab_10.service.BusinessRuleException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Insurance payment: the insurer covers a percentage and the patient pays the remainder.
 *
 * @author syedahmed
 * @version 1.0
 */
public class InsurancePayment implements PaymentMethod {

    private final String insuranceId;
    private final int coveredPercent;

    /**
     * @param insuranceId   member id
     * @param coveredPercent share covered by the insurer, 0 to 100
     */
    public InsurancePayment(String insuranceId, int coveredPercent) {
        this.insuranceId = insuranceId == null ? "" : insuranceId.trim();
        this.coveredPercent = coveredPercent;
    }

    @Override
    public PaymentKind kind() {
        return PaymentKind.INSURANCE;
    }

    @Override
    public void validate(BigDecimal fee) {
        if (insuranceId.isEmpty()) {
            throw new BusinessRuleException("Enter the insurance id.");
        }
        if (coveredPercent < 0 || coveredPercent > 100) {
            throw new BusinessRuleException("Covered share must be between 0 and 100.");
        }
    }

    @Override
    public BigDecimal patientShare(BigDecimal fee) {
        return fee.multiply(BigDecimal.valueOf(100 - coveredPercent)).divide(BigDecimal.valueOf(100), 2,
                RoundingMode.HALF_UP);
    }

    @Override
    public String reference() {
        return insuranceId + " (" + coveredPercent + "% covered)";
    }
}
