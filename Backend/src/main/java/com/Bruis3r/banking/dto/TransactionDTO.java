package com.Bruis3r.banking.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Transaction.
 * Contains all possible fields for all transaction types.
 * Null values indicate fields not applicable to the specific type.
 */
public record TransactionDTO(
        Long id,
        String type, // "PAYMENT", "INCOMING_TRANSFER", "OUTGOING_TRANSFER"
        LocalDate date,
        double amount,
        double calculatedAmount,
        String description,
        // Payment-specific fields (null for transfers)
        Double incomingInterest,
        Double outgoingInterest,
        // Transfer-specific fields (null for payments)
        String sender,
        String recipient,
        LocalDateTime createdAt) {
}