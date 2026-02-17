package com.Bruis3r.banking.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Account.
 * Used to expose account data without exposing the entity directly.
 */
/**
 * this is a record and not a class , perfect for DTO since they only carry data
 * from one layer to another
 */
public record AccountDTO(
        Long id,
        String name,
        double balance,
        int transactionCount,
        LocalDateTime createdAt) {
    /**
     * java will aut generate the entire body for this record
     * all the constructors and even the getters are setters
     */
}