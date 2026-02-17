package com.Bruis3r.banking.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Request DTO for creating a new transaction.
 */
public record CreateTransactionRequest(
        @NotNull(message = "Transaction type is required") TransactionType type,

        @NotNull(message = "Date is required") LocalDate date,

        @NotNull(message = "Amount is required") Double amount,

        String description,

        // For transfers only
        String sender,
        String recipient) {
    /**
     * Supported transaction types.
     */
    public enum TransactionType {
        PAYMENT,
        INCOMING_TRANSFER,
        OUTGOING_TRANSFER
    }
}
