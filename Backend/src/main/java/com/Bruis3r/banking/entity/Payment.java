package com.Bruis3r.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a payment transaction (deposit or withdrawal).
 */

@Entity
@Table(name = "payments")
@DiscriminatorValue("PAYMENT")
public class Payment extends Transaction {

    /**
     * Interest rate applied to deposits (incoming funds).
     * Valid range: [0.0, 1.0] (0% to 100%)
     */
    @Column(name = "incoming_interest", nullable = false)
    private double incomingInterest;

    /**
     * Interest rate applied to withdrawals (outgoing funds).
     * Valid range: [0.0, 1.0] (0% to 100%)
     */
    @Column(name = "outgoing_interest", nullable = false)
    private double outgoingInterest;

    public Payment() {
        super();
    }

    public Payment(LocalDate date, double amount, String description) {
        super(date, amount, description);
    }

    public Payment(LocalDate date, double amount, String description,
            double incomingInterest, double outgoingInterest) {
        super(date, amount, description);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    /**
     * Calculates the effective payment amount after interest.
     *
     * Preserved from original Payment.java:
     * - if (amount > 0): return amount - (amount * incomingInterest);
     * - else: return amount + (amount * outgoingInterest);
     */
    @Override
    public double calculate() {
        if (getAmount() > 0) {
            // Deposit: Bank takes a fee (reduces amount received)
            return getAmount() - (getAmount() * incomingInterest);
        } else {
            // Withdrawal: Bank adds a fee (increases amount deducted)
            return getAmount() + (getAmount() * outgoingInterest);
        }
    }

    public double getIncomingInterest() {
        return incomingInterest;
    }

    /**
     * Sets the incoming interest rate.
     * Validates that the rate is between 0 and 1.
     */
    public void setIncomingInterest(double incomingInterest) {
        if (incomingInterest < 0.0 || incomingInterest > 1.0) {
            throw new IllegalArgumentException(
                    "incomingInterest must be between 0 and 1, got: " + incomingInterest);
        }
        this.incomingInterest = incomingInterest;
    }

    public double getOutgoingInterest() {
        return outgoingInterest;
    }

    /**
     * Sets the outgoing interest rate.
     * Validates that the rate is between 0 and 1.
     */
    public void setOutgoingInterest(double outgoingInterest) {
        if (outgoingInterest < 0.0 || outgoingInterest > 1.0) {
            throw new IllegalArgumentException(
                    "outgoingInterest must be between 0 and 1, got: " + outgoingInterest);
        }
        this.outgoingInterest = outgoingInterest;
    }

    @Override
    public String toString() {
        return "Payment{" + super.toString() +
                ", incomingInterest=" + incomingInterest +
                ", outgoingInterest=" + outgoingInterest +
                ", calculatedAmount=" + calculate() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj))
            return false;
        if (!(obj instanceof Payment))
            return false;
        Payment other = (Payment) obj;
        return Double.compare(this.incomingInterest, other.incomingInterest) == 0 &&
                Double.compare(this.outgoingInterest, other.outgoingInterest) == 0;
    }
}