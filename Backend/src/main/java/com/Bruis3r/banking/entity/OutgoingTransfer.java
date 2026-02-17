package com.Bruis3r.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a transfer that deducts funds from the account.
 */
@Entity
@DiscriminatorValue("OUTGOING_TRANSFER")
public class OutgoingTransfer extends Transfer {

    // ==================== Constructors ====================

    public OutgoingTransfer() {
        super();
    }

    public OutgoingTransfer(LocalDate date, double amount, String description,
            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    // ==================== Calculate Method ====================

    /**
     * Returns the negative of the transfer amount.
     *
     * Preserved from original OutgoingTransfer.java:
     * return -super.calculate();
     */
    @Override
    public double calculate() {
        return -super.calculate();
    }

    @Override
    public String toString() {
        return "OutgoingTransfer{" + super.toString() + "}";
    }
}