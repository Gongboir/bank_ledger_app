package com.Bruis3r.banking.repository;

import com.Bruis3r.banking.entity.Account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for Account entities.
 *
 * Provides CRUD operations and custom queries.
 * 
 * accountRepository.save(account) // INSERT or UPDATE
 * accountRepository.findById(1L) // SELECT WHERE id = 1
 * accountRepository.findAll() // SELECT * FROM accounts
 * accountRepository.deleteById(1L) // DELETE WHERE id = 1
 * accountRepository.count() // SELECT COUNT(*)
 *
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Find account by name.
     */
    Optional<Account> findByName(String name);

    /**
     * Check if account with name exists.
     */
    boolean existsByName(String name);

    /**
     * Find account with transactions eagerly loaded.
     * Avoids LazyInitializationException when accessing transactions outside
     * transaction.
     */
    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.transactions WHERE a.id = :id")
    Optional<Account> findByIdWithTransactions(Long id);

    /**
     * Find account by name with transactions eagerly loaded.
     */
    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.transactions WHERE a.name = :name")
    Optional<Account> findByNameWithTransactions(String name);
}
