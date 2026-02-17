package com.Bruis3r.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity representing a bank account.
 */
@Entity
@Table(name = "accounts") // this will be my entity for my accounts column
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    /**
     * One-to-many relationship with transactions. cause one account can be mapped
     * to many trasactions
     * - CascadeType.ALL: Operations cascade to transactions
     * - orphanRemoval: Deleting from list removes from DB
     * - FetchType.LAZY: Transactions loaded on demand (performance)
     */
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Transaction> transactions = new ArrayList<>();
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ==================== Constructors ====================

    public Account() {
        this.createdAt = LocalDateTime.now();
    }

    public Account(String name) {
        this();
        this.name = name;
    }

    // ==================== Getters & Setters ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // ==================== Helper Methods ====================

    /**
     * Adds a transaction to this account.
     * Maintains bidirectional relationship.
     */
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
        transaction.setAccount(this);
    }

    /**
     * Removes a transaction from this account.
     * Maintains bidirectional relationship.
     */
    public void removeTransaction(Transaction transaction) {
        transactions.remove(transaction);
        transaction.setAccount(null);
    }

    @Override
    public String toString() {
        return "Account{id=" + id + ", name='" + name + "', transactionCount=" + transactions.size() + "}";
    }
}