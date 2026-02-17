package com.Bruis3r.banking.dto;

import java.time.LocalDateTime;

/**
 * Standard error response DTO.
 */
public record ErrorResponse(
        String code,
        String message,
        LocalDateTime timestamp) {
    public ErrorResponse(String code, String message) {
        this(code, message, LocalDateTime.now());
    }
}
