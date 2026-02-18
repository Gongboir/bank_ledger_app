package com.Bruis3r.banking.mapper;

import com.Bruis3r.banking.dto.AccountDTO;
import com.Bruis3r.banking.entity.Account;
import com.Bruis3r.banking.entity.Transaction;

/**
 * Mapper for converting between Account entity and DTO.
 */
public class AccountMapper {

    private AccountMapper() {
    }

    /**
     * Convert Account entity to DTO.
     * Calculates balance by summing all transaction.calculate() values.
     */
    public static AccountDTO toDTO(Account account) {
        double balance = account.getTransactions().stream()
                .mapToDouble(Transaction::calculate)
                .sum();

        return new AccountDTO(
                account.getId(),
                account.getName(),
                balance,
                account.getTransactions().size(),
                account.getCreatedAt());
    }

    /**
     * Convert Account entity to DTO with pre-calculated balance.
     */
    public static AccountDTO toDTO(Account account, double balance) {
        return new AccountDTO(
                account.getId(),
                account.getName(),
                balance,
                account.getTransactions().size(),
                account.getCreatedAt());
    }
}