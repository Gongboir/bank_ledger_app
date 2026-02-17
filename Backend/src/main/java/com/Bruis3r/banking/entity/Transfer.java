package com.Bruis3r.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a money transfer between parties.
 */

@Entity
@Table(name = "transfers")
@DiscriminatorValue("TRANSFER")
public class Transfer extends Transaction {

    /**
     * The name/identifier of the sender.
     */
    @Column
    private String sender;

    /**
     * The name/identifier of the recipient.
     */
    @Column
    private String recipient;

    // ==================== Constructors ====================

    public Transfer() {
        super();
    }

    public Transfer(LocalDate date, double amount, String description) {
        super(date, amount, description);
    }

    public Transfer(LocalDate date, double amount, String description,
            String sender, String recipient) {
        super(date, amount, description);
        this.sender = sender;
        this.recipient = recipient;
    }

    // ==================== Calculate Method ====================

    /**
     * Returns the transfer amount unchanged.
     * Transfers do not apply any interest.
     *
     * Preserved from original Transfer.java:
     * return amount;
     */
    @Override
    public double calculate() {
        return getAmount();
    }

    // ==================== Getters & Setters ====================

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    /**
     * Overrides setAmount to enforce positive values.
     * Preserved from original Transfer.java
     */
    @Override
    public void setAmount(double amount) {
        if (amount <= 0.0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be positive (> 0), got: " + amount);
        }
        super.setAmount(amount);
    }

    @Override
    public String toString() {
        return "Transfer{" + super.toString() +
                ", sender='" + sender + "'" +
                ", recipient='" + recipient + "'" +
                ", calculatedAmount=" + calculate() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj))
            return false;
        if (!(obj instanceof Transfer))
            return false;
        Transfer other = (Transfer) obj;
        return (sender == null ? other.sender == null : sender.equals(other.sender)) &&
                (recipient == null ? other.recipient == null : recipient.equals(other.recipient));
    }
}