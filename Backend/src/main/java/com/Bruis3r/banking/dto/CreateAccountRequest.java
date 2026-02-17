package com.Bruis3r.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new account.
 */
public record CreateAccountRequest(
        @NotBlank(message = "Account name is required") @Size(min = 1, max = 255, message = "Account name must be between 1 and 255 characters") String name) {
}
