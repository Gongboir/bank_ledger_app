package com.Bruis3r.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

//Abstract base entity for all transaction types.
// Uses JOINED inheritance strategy:

@Entity
@Table(name = "transactions")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "transaction_type", // column name is DB
        discriminatorType = DiscriminatorType.STRING) // stored as a string/VARCHAR
public abstract class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Db will autoincrement
    private Long id;

    // Transaction date.
    @Column(nullable = false)
    private LocalDate date;

    // trasaction amount
    @Column(nullable = false)
    private double amount;

    /**
     * description of the transaction.
     */
    @Column(length = 500)
    private String description;

    // The account this transaction belongs to.
    // FetchType.LAZY for performance (account loaded on demand).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // --------constructors

    protected Transaction() {
        this.createdAt = LocalDateTime.now();
    }

    protected Transaction(LocalDate date, double amount, String description) {
        this();
        this.date = date;
        this.amount = amount;
        this.description = description;
    }

    public abstract double calculate();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", date=" + date + ", amount=" + amount +
                ", description='" + description + "'}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Transaction))
            return false;
        Transaction other = (Transaction) obj;
        return Double.compare(other.amount, this.amount) == 0 &&
                this.date.equals(other.date) &&
                (this.description == null ? other.description == null : this.description.equals(other.description));
    }

    @Override
    public int hashCode() {
        int result = date != null ? date.hashCode() : 0;
        result = 31 * result + Double.hashCode(amount);
        result = 31 * result + (description != null ? description.hashCode() : 0);
        return result;
    }
}