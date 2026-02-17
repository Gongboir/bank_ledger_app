package com.Bruis3r.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a transfer that adds funds to the account.
 */
@Entity
@DiscriminatorValue("INCOMING_TRANSFER")
public class IncomingTransfer extends Transfer {

    public IncomingTransfer() {
        super();
    }

    public IncomingTransfer(LocalDate date, double amount, String description,
            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    // calculate() inherited from Transfer - returns positive amount

    @Override
    public String toString() {
        return "IncomingTransfer{" + super.toString() + "}";
    }
}