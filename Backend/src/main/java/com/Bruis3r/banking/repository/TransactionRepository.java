package com.Bruis3r.banking.repository;

import com.Bruis3r.banking.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for Transaction entities.
 *
 * Provides CRUD operations and custom queries for all transaction types.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Find all transactions for an account.
     */
    List<Transaction> findByAccountId(Long accountId);

    /**
     * Find all transactions for an account, ordered by date ascending.
     */
    List<Transaction> findByAccountIdOrderByDateAsc(Long accountId);

    /**
     * Find all transactions for an account, ordered by date descending.
     */
    List<Transaction> findByAccountIdOrderByDateDesc(Long accountId);

    /**
     * Check if transaction exists in account.
     */
    boolean existsByIdAndAccountId(Long transactionId, Long accountId);

    /**
     * Delete transaction by ID and account ID.
     */
    void deleteByIdAndAccountId(Long transactionId, Long accountId);

    /**
     * Calculate sum of all transaction amounts for an account.
     * Note: This returns raw amounts, not calculated values.
     * For accurate balance, use service layer with calculate() method.
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.account.id = :accountId")
    double sumAmountByAccountId(@Param("accountId") Long accountId);
}
