package com.mycompany.lab_10.model;

/**
 * Ways a patient can pay.
 *
 * @author syedahmed
 * @version 1.0
 */
public enum PaymentKind {
    CARD("Card"), INSURANCE("Insurance"), CASH("Cash");

    private final String label;

    PaymentKind(String label) {
        this.label = label;
    }

    /** @return display label */
    public String label() {
        return label;
    }
}
