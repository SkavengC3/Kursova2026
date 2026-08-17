package ua.edu.fczi.ticketbooking.service;

import java.math.BigDecimal;

/** Підтвердження проведеної оплати. */
public final class PaymentReceipt {
    private final String transactionId;
    private final BigDecimal amount;

    public PaymentReceipt(String transactionId, BigDecimal amount) {
        this.transactionId = transactionId;
        this.amount = amount;
    }

    public String transactionId() {
        return transactionId;
    }

    public BigDecimal amount() {
        return amount;
    }
}
