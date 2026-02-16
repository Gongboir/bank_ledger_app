# Bank Ledger Platform - Complete Implementation Guide

**Author:** Arjeet Gongboir
**Version:** 1.0
**Target:** Full-Stack Web Application

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Technology Stack](#2-technology-stack)
3. [Project Setup](#3-project-setup)
4. [Phase 1: Spring Boot Backend](#4-phase-1-spring-boot-backend)
5. [Phase 2: JPA Entities](#5-phase-2-jpa-entities)
6. [Phase 3: Repository Layer](#6-phase-3-repository-layer)
7. [Phase 4: DTO Layer](#7-phase-4-dto-layer)
8. [Phase 5: Service Layer](#8-phase-5-service-layer)
9. [Phase 6: REST Controllers](#9-phase-6-rest-controllers)
10. [Phase 7: Exception Handling](#10-phase-7-exception-handling)
11. [Phase 8: NodeJS Audit Service](#11-phase-8-nodejs-audit-service)
12. [Phase 9: Angular Frontend](#12-phase-9-angular-frontend)
13. [Phase 10: Testing & Verification](#13-phase-10-testing--verification)
14. [Interview Talking Points](#14-interview-talking-points)

---

## 1. Project Overview

### Original System (JavaFX Desktop App)

- **Transaction hierarchy:** `Transaction` (abstract) → `Payment`, `Transfer` → `IncomingTransfer`, `OutgoingTransfer`
- **Business logic:** Bank applies interest rates to payments, balance = sum of calculated transactions
- **Persistence:** JSON files via Gson

### Target System (Full-Stack Web Platform)

- **Frontend:** Angular SPA
- **Backend:** Spring Boot REST API
- **ORM:** Hibernate/JPA with JOINED inheritance
- **Database:** H2 (embedded)
- **Audit:** NodeJS microservice

### Architecture Diagram

```
┌─────────────────┐         ┌─────────────────────┐         ┌──────────────────┐
│                 │  HTTP   │                     │  HTTP   │                  │
│  Angular App    │────────▶│  Spring Boot API    │────────▶│  NodeJS Audit    │
│  (Port 4200)    │         │  (Port 8080)        │         │  (Port 3000)     │
│                 │         │                     │         │                  │
└─────────────────┘         └──────────┬──────────┘         └──────────────────┘
                                       │
                                       │ JPA/Hibernate
                                       ▼
                            ┌─────────────────────┐
                            │     H2 Database     │
                            │   (Embedded/File)   │
                            └─────────────────────┘
```

---

## 2. Technology Stack

| Layer            | Technology        | Version |
| ---------------- | ----------------- | ------- |
| Frontend         | Angular           | 17+     |
| Backend          | Spring Boot       | 3.2+    |
| ORM              | Hibernate/JPA     | 6.4+    |
| Database         | H2                | 2.2+    |
| Migrations       | Flyway            | 10+     |
| Audit Service    | Node.js + Express | 20+     |
| Build (Backend)  | Maven             | 3.9+    |
| Build (Frontend) | npm               | 10+     |

### Prerequisites

Install these before starting:

```bash
# Java 17+
java -version

# Maven
mvn -version

# Node.js 20+
node -v
npm -v

# Angular CLI
npm install -g @angular/cli
ng version
```

---

## 3. Project Setup

### 3.1 Create Project Directory Structure

```bash
# Create new project directory
mkdir bank-ledger-platform
cd bank-ledger-platform

# Create subdirectories
mkdir -p backend/src/main/java/de/fhaachen/banking/{config,controller,dto,entity,exception,mapper,repository,service}
mkdir -p backend/src/main/resources/db/migration
mkdir -p backend/src/test/java/de/fhaachen/banking
mkdir -p audit-service/src/{routes,services,storage}
mkdir -p audit-service/data
mkdir -p frontend
```

### 3.2 Final Directory Structure

```
bank-ledger-platform/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/de/fhaachen/banking/
│       │   │   ├── BankingApplication.java
│       │   │   ├── config/
│       │   │   │   ├── CorsConfig.java
│       │   │   │   └── RestTemplateConfig.java
│       │   │   ├── controller/
│       │   │   │   ├── AccountController.java
│       │   │   │   ├── TransactionController.java
│       │   │   │   └── AuditController.java
│       │   │   ├── dto/
│       │   │   │   ├── AccountDTO.java
│       │   │   │   ├── TransactionDTO.java
│       │   │   │   ├── CreateAccountRequest.java
│       │   │   │   ├── CreateTransactionRequest.java
│       │   │   │   ├── BalanceResponse.java
│       │   │   │   └── ErrorResponse.java
│       │   │   ├── entity/
│       │   │   │   ├── Account.java
│       │   │   │   ├── Transaction.java
│       │   │   │   ├── Payment.java
│       │   │   │   ├── Transfer.java
│       │   │   │   ├── IncomingTransfer.java
│       │   │   │   └── OutgoingTransfer.java
│       │   │   ├── exception/
│       │   │   │   ├── AccountAlreadyExistsException.java
│       │   │   │   ├── AccountDoesNotExistException.java
│       │   │   │   ├── TransactionAlreadyExistsException.java
│       │   │   │   ├── TransactionDoesNotExistException.java
│       │   │   │   ├── TransactionAttributeException.java
│       │   │   │   └── GlobalExceptionHandler.java
│       │   │   ├── mapper/
│       │   │   │   ├── AccountMapper.java
│       │   │   │   └── TransactionMapper.java
│       │   │   ├── repository/
│       │   │   │   ├── AccountRepository.java
│       │   │   │   └── TransactionRepository.java
│       │   │   └── service/
│       │   │       ├── BankService.java
│       │   │       ├── BankServiceImpl.java
│       │   │       └── AuditClient.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/
│       │           └── V1__initial_schema.sql
│       └── test/
│           └── java/de/fhaachen/banking/
│               ├── service/BankServiceTest.java
│               └── controller/AccountControllerTest.java
├── audit-service/
│   ├── package.json
│   ├── src/
│   │   ├── index.js
│   │   ├── routes/
│   │   │   └── audit.routes.js
│   │   ├── services/
│   │   │   └── audit.service.js
│   │   └── storage/
│   │       └── file-storage.js
│   └── data/
│       └── events.json
├── frontend/
│   └── (Angular project files)
├── docker-compose.yml
└── README.md
```

---

## 4. Phase 1: Spring Boot Backend

### 4.1 Create `backend/pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.2</version>
        <relativePath/>
    </parent>

    <groupId>de.fhaachen</groupId>
    <artifactId>banking</artifactId>
    <version>1.0.0</version>
    <name>Bank Ledger Platform</name>
    <description>Banking platform with Spring Boot, Hibernate, and Angular</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Database -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Flyway Migrations -->
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>

        <!-- Lombok (optional, reduces boilerplate) -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 4.2 Create `backend/src/main/resources/application.yml`

```yaml
spring:
  application:
    name: bank-ledger-platform

  # H2 Database Configuration
  datasource:
    url: jdbc:h2:file:./data/bankdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:

  # H2 Console (for debugging)
  h2:
    console:
      enabled: true
      path: /h2-console
      settings:
        web-allow-others: false

  # JPA/Hibernate Configuration
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: validate # Flyway handles schema
    show-sql: true
    properties:
      hibernate:
        format_sql: true

  # Flyway Configuration
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true

# Bank Configuration (preserved from PrivateBank)
bank:
  name: "Private Bank"
  incoming-interest: 0.05 # 5% fee on deposits
  outgoing-interest: 0.10 # 10% fee on withdrawals

# Audit Service Configuration
audit:
  service:
    url: http://localhost:3000
    enabled: true

# Server Configuration
server:
  port: 8080

# CORS Configuration
cors:
  allowed-origins: http://localhost:4200
```

### 4.3 Create `backend/src/main/java/de/fhaachen/banking/BankingApplication.java`

```java
package de.fhaachen.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main entry point for the Bank Ledger Platform.
 *
 * This application provides:
 * - REST API for account and transaction management
 * - JPA/Hibernate persistence with H2 database
 * - Audit event emission to NodeJS microservice
 */
@SpringBootApplication
@EnableAsync  // For async audit event emission
public class BankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingApplication.class, args);
    }
}
```

### 4.4 Create `backend/src/main/java/de/fhaachen/banking/config/CorsConfig.java`

```java
package de.fhaachen.banking.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

/**
 * CORS configuration to allow Angular frontend to communicate with the API.
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        return new CorsFilter(source);
    }
}
```

### 4.5 Create `backend/src/main/java/de/fhaachen/banking/config/RestTemplateConfig.java`

```java
package de.fhaachen.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for RestTemplate used to communicate with the audit service.
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

---

## 5. Phase 2: JPA Entities

### 5.1 Create `backend/src/main/resources/db/migration/V1__initial_schema.sql`

```sql
-- Flyway Migration V1: Initial Schema
-- Creates tables for accounts and transactions with JOINED inheritance

-- Accounts table
CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Base transactions table (for JOINED inheritance)
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_type VARCHAR(31) NOT NULL,
    date DATE NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    description VARCHAR(500),
    account_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

-- Payments table (extends transactions)
CREATE TABLE payments (
    id BIGINT PRIMARY KEY,
    incoming_interest DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    outgoing_interest DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    CONSTRAINT fk_payments_transaction
        FOREIGN KEY (id) REFERENCES transactions(id) ON DELETE CASCADE
);

-- Transfers table (extends transactions)
CREATE TABLE transfers (
    id BIGINT PRIMARY KEY,
    sender VARCHAR(255),
    recipient VARCHAR(255),
    transfer_type VARCHAR(31),
    CONSTRAINT fk_transfers_transaction
        FOREIGN KEY (id) REFERENCES transactions(id) ON DELETE CASCADE
);

-- Indexes for performance
CREATE INDEX idx_transactions_account_id ON transactions(account_id);
CREATE INDEX idx_transactions_date ON transactions(date);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);
CREATE INDEX idx_accounts_name ON accounts(name);
```

### 5.2 Create `backend/src/main/java/de/fhaachen/banking/entity/Account.java`

```java
package de.fhaachen.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity representing a bank account.
 *
 * In the original system, accounts were implicit (Map keys).
 * This promotes Account to a first-class entity with proper relationships.
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    /**
     * One-to-many relationship with transactions.
     * - CascadeType.ALL: Operations cascade to transactions
     * - orphanRemoval: Deleting from list removes from DB
     * - FetchType.LAZY: Transactions loaded on demand (performance)
     */
    @OneToMany(
        mappedBy = "account",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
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
```

### 5.3 Create `backend/src/main/java/de/fhaachen/banking/entity/Transaction.java`

```java
package de.fhaachen.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Abstract base entity for all transaction types.
 *
 * Uses JOINED inheritance strategy:
 * - Base table 'transactions' contains common fields
 * - Subclass tables (payments, transfers) contain specific fields
 * - Discriminator column identifies the transaction type
 *
 * Preserved from original: Transaction.java
 * - date, amount, description fields
 * - abstract calculate() method
 */
@Entity
@Table(name = "transactions")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(
    name = "transaction_type",
    discriminatorType = DiscriminatorType.STRING
)
public abstract class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Transaction date.
     * Changed from String (DD.MM.YYYY) to LocalDate for proper database storage.
     */
    @Column(nullable = false)
    private LocalDate date;

    /**
     * Transaction amount.
     * For Payment: positive = deposit, negative = withdrawal
     * For Transfer: always positive (direction determined by subclass)
     */
    @Column(nullable = false)
    private double amount;

    /**
     * Optional description of the transaction.
     */
    @Column(length = 500)
    private String description;

    /**
     * The account this transaction belongs to.
     * FetchType.LAZY for performance (account loaded on demand).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ==================== Constructors ====================

    protected Transaction() {
        this.createdAt = LocalDateTime.now();
    }

    protected Transaction(LocalDate date, double amount, String description) {
        this();
        this.date = date;
        this.amount = amount;
        this.description = description;
    }

    // ==================== Abstract Method ====================

    /**
     * Calculates the effective amount of this transaction.
     *
     * Subclass implementations:
     * - Payment: Applies interest rates based on amount sign
     * - IncomingTransfer: Returns positive amount
     * - OutgoingTransfer: Returns negative amount
     *
     * Preserved from original Transaction.java
     */
    public abstract double calculate();

    // ==================== Getters & Setters ====================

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

    /**
     * Equality check based on date, amount, and description.
     * Preserved from original Transaction.java
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Transaction)) return false;
        Transaction other = (Transaction) obj;
        return Double.compare(other.amount, this.amount) == 0 &&
               this.date.equals(other.date) &&
               (this.description == null ? other.description == null :
                this.description.equals(other.description));
    }

    @Override
    public int hashCode() {
        int result = date != null ? date.hashCode() : 0;
        result = 31 * result + Double.hashCode(amount);
        result = 31 * result + (description != null ? description.hashCode() : 0);
        return result;
    }
}
```

### 5.4 Create `backend/src/main/java/de/fhaachen/banking/entity/Payment.java`

```java
package de.fhaachen.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a payment transaction (deposit or withdrawal).
 *
 * Business Logic (preserved from original Payment.java):
 * - Positive amount = deposit → subtract incomingInterest
 * - Negative amount = withdrawal → add outgoingInterest
 *
 * Formula:
 * - Deposit:    amount - (amount * incomingInterest)
 * - Withdrawal: amount + (amount * outgoingInterest)
 */
@Entity
@Table(name = "payments")
@DiscriminatorValue("PAYMENT")
public class Payment extends Transaction {

    /**
     * Interest rate applied to deposits (incoming funds).
     * Valid range: [0.0, 1.0] (0% to 100%)
     */
    @Column(name = "incoming_interest", nullable = false)
    private double incomingInterest;

    /**
     * Interest rate applied to withdrawals (outgoing funds).
     * Valid range: [0.0, 1.0] (0% to 100%)
     */
    @Column(name = "outgoing_interest", nullable = false)
    private double outgoingInterest;

    // ==================== Constructors ====================

    public Payment() {
        super();
    }

    public Payment(LocalDate date, double amount, String description) {
        super(date, amount, description);
    }

    public Payment(LocalDate date, double amount, String description,
                   double incomingInterest, double outgoingInterest) {
        super(date, amount, description);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    // ==================== Calculate Method ====================

    /**
     * Calculates the effective payment amount after interest.
     *
     * Preserved from original Payment.java:
     * - if (amount > 0): return amount - (amount * incomingInterest);
     * - else: return amount + (amount * outgoingInterest);
     */
    @Override
    public double calculate() {
        if (getAmount() > 0) {
            // Deposit: Bank takes a fee (reduces amount received)
            return getAmount() - (getAmount() * incomingInterest);
        } else {
            // Withdrawal: Bank adds a fee (increases amount deducted)
            return getAmount() + (getAmount() * outgoingInterest);
        }
    }

    // ==================== Getters & Setters ====================

    public double getIncomingInterest() {
        return incomingInterest;
    }

    /**
     * Sets the incoming interest rate.
     * Validates that the rate is between 0 and 1.
     */
    public void setIncomingInterest(double incomingInterest) {
        if (incomingInterest < 0.0 || incomingInterest > 1.0) {
            throw new IllegalArgumentException(
                "incomingInterest must be between 0 and 1, got: " + incomingInterest);
        }
        this.incomingInterest = incomingInterest;
    }

    public double getOutgoingInterest() {
        return outgoingInterest;
    }

    /**
     * Sets the outgoing interest rate.
     * Validates that the rate is between 0 and 1.
     */
    public void setOutgoingInterest(double outgoingInterest) {
        if (outgoingInterest < 0.0 || outgoingInterest > 1.0) {
            throw new IllegalArgumentException(
                "outgoingInterest must be between 0 and 1, got: " + outgoingInterest);
        }
        this.outgoingInterest = outgoingInterest;
    }

    @Override
    public String toString() {
        return "Payment{" + super.toString() +
               ", incomingInterest=" + incomingInterest +
               ", outgoingInterest=" + outgoingInterest +
               ", calculatedAmount=" + calculate() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        if (!(obj instanceof Payment)) return false;
        Payment other = (Payment) obj;
        return Double.compare(this.incomingInterest, other.incomingInterest) == 0 &&
               Double.compare(this.outgoingInterest, other.outgoingInterest) == 0;
    }
}
```

### 5.5 Create `backend/src/main/java/de/fhaachen/banking/entity/Transfer.java`

```java
package de.fhaachen.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a money transfer between parties.
 *
 * Business Logic (preserved from original Transfer.java):
 * - Amount must always be positive (> 0)
 * - No interest is applied to transfers
 * - Sender and recipient identify the parties involved
 */
@Entity
@Table(name = "transfers")
@DiscriminatorValue("TRANSFER")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "transfer_type")
public class Transfer extends Transaction {

    /**
     * The name/identifier of the sender.
     */
    @Column
    private String sender;

    /**
     * The name/identifier of the recipient.
     */
    @Column
    private String recipient;

    // ==================== Constructors ====================

    public Transfer() {
        super();
    }

    public Transfer(LocalDate date, double amount, String description) {
        super(date, amount, description);
    }

    public Transfer(LocalDate date, double amount, String description,
                    String sender, String recipient) {
        super(date, amount, description);
        this.sender = sender;
        this.recipient = recipient;
    }

    // ==================== Calculate Method ====================

    /**
     * Returns the transfer amount unchanged.
     * Transfers do not apply any interest.
     *
     * Preserved from original Transfer.java:
     * return amount;
     */
    @Override
    public double calculate() {
        return getAmount();
    }

    // ==================== Getters & Setters ====================

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    /**
     * Overrides setAmount to enforce positive values.
     * Preserved from original Transfer.java
     */
    @Override
    public void setAmount(double amount) {
        if (amount <= 0.0) {
            throw new IllegalArgumentException(
                "Transfer amount must be positive (> 0), got: " + amount);
        }
        super.setAmount(amount);
    }

    @Override
    public String toString() {
        return "Transfer{" + super.toString() +
               ", sender='" + sender + "'" +
               ", recipient='" + recipient + "'" +
               ", calculatedAmount=" + calculate() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        if (!(obj instanceof Transfer)) return false;
        Transfer other = (Transfer) obj;
        return (sender == null ? other.sender == null : sender.equals(other.sender)) &&
               (recipient == null ? other.recipient == null : recipient.equals(other.recipient));
    }
}
```

### 5.6 Create `backend/src/main/java/de/fhaachen/banking/entity/IncomingTransfer.java`

```java
package de.fhaachen.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a transfer that adds funds to the account.
 *
 * Business Logic (preserved from original IncomingTransfer.java):
 * - calculate() returns positive amount (inherited from Transfer)
 * - Used when the account is the recipient of the transfer
 */
@Entity
@DiscriminatorValue("INCOMING_TRANSFER")
public class IncomingTransfer extends Transfer {

    // ==================== Constructors ====================

    public IncomingTransfer() {
        super();
    }

    public IncomingTransfer(LocalDate date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    // calculate() inherited from Transfer - returns positive amount

    @Override
    public String toString() {
        return "IncomingTransfer{" + super.toString() + "}";
    }
}
```

### 5.7 Create `backend/src/main/java/de/fhaachen/banking/entity/OutgoingTransfer.java`

```java
package de.fhaachen.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a transfer that deducts funds from the account.
 *
 * Business Logic (preserved from original OutgoingTransfer.java):
 * - calculate() returns NEGATIVE amount
 * - Used when the account is the sender of the transfer
 */
@Entity
@DiscriminatorValue("OUTGOING_TRANSFER")
public class OutgoingTransfer extends Transfer {

    // ==================== Constructors ====================

    public OutgoingTransfer() {
        super();
    }

    public OutgoingTransfer(LocalDate date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    // ==================== Calculate Method ====================

    /**
     * Returns the negative of the transfer amount.
     *
     * Preserved from original OutgoingTransfer.java:
     * return -super.calculate();
     */
    @Override
    public double calculate() {
        return -super.calculate();
    }

    @Override
    public String toString() {
        return "OutgoingTransfer{" + super.toString() + "}";
    }
}
```

---

## 6. Phase 3: Repository Layer

### 6.1 Create `backend/src/main/java/de/fhaachen/banking/repository/AccountRepository.java`

```java
package de.fhaachen.banking.repository;

import de.fhaachen.banking.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for Account entities.
 *
 * Provides CRUD operations and custom queries.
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
     * Avoids LazyInitializationException when accessing transactions outside transaction.
     */
    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.transactions WHERE a.id = :id")
    Optional<Account> findByIdWithTransactions(Long id);

    /**
     * Find account by name with transactions eagerly loaded.
     */
    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.transactions WHERE a.name = :name")
    Optional<Account> findByNameWithTransactions(String name);
}
```

### 6.2 Create `backend/src/main/java/de/fhaachen/banking/repository/TransactionRepository.java`

```java
package de.fhaachen.banking.repository;

import de.fhaachen.banking.entity.Transaction;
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
```

---

## 7. Phase 4: DTO Layer

### 7.1 Create `backend/src/main/java/de/fhaachen/banking/dto/AccountDTO.java`

```java
package de.fhaachen.banking.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Account.
 * Used to expose account data without exposing the entity directly.
 */
public record AccountDTO(
    Long id,
    String name,
    double balance,
    int transactionCount,
    LocalDateTime createdAt
) {}
```

### 7.2 Create `backend/src/main/java/de/fhaachen/banking/dto/TransactionDTO.java`

```java
package de.fhaachen.banking.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Transaction.
 * Contains all possible fields for all transaction types.
 * Null values indicate fields not applicable to the specific type.
 */
public record TransactionDTO(
    Long id,
    String type,           // "PAYMENT", "INCOMING_TRANSFER", "OUTGOING_TRANSFER"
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
    LocalDateTime createdAt
) {}
```

### 7.3 Create `backend/src/main/java/de/fhaachen/banking/dto/CreateAccountRequest.java`

```java
package de.fhaachen.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new account.
 */
public record CreateAccountRequest(
    @NotBlank(message = "Account name is required")
    @Size(min = 1, max = 255, message = "Account name must be between 1 and 255 characters")
    String name
) {}
```

### 7.4 Create `backend/src/main/java/de/fhaachen/banking/dto/CreateTransactionRequest.java`

```java
package de.fhaachen.banking.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Request DTO for creating a new transaction.
 */
public record CreateTransactionRequest(
    @NotNull(message = "Transaction type is required")
    TransactionType type,

    @NotNull(message = "Date is required")
    LocalDate date,

    @NotNull(message = "Amount is required")
    Double amount,

    String description,

    // For transfers only
    String sender,
    String recipient
) {
    /**
     * Supported transaction types.
     */
    public enum TransactionType {
        PAYMENT,
        INCOMING_TRANSFER,
        OUTGOING_TRANSFER
    }
}
```

### 7.5 Create `backend/src/main/java/de/fhaachen/banking/dto/BalanceResponse.java`

```java
package de.fhaachen.banking.dto;

/**
 * Response DTO for account balance.
 */
public record BalanceResponse(
    double balance
) {}
```

### 7.6 Create `backend/src/main/java/de/fhaachen/banking/dto/ErrorResponse.java`

```java
package de.fhaachen.banking.dto;

import java.time.LocalDateTime;

/**
 * Standard error response DTO.
 */
public record ErrorResponse(
    String code,
    String message,
    LocalDateTime timestamp
) {
    public ErrorResponse(String code, String message) {
        this(code, message, LocalDateTime.now());
    }
}
```

---

## 8. Phase 5: Service Layer

### 8.1 Create `backend/src/main/java/de/fhaachen/banking/mapper/AccountMapper.java`

```java
package de.fhaachen.banking.mapper;

import de.fhaachen.banking.dto.AccountDTO;
import de.fhaachen.banking.entity.Account;
import de.fhaachen.banking.entity.Transaction;

/**
 * Mapper for converting between Account entity and DTO.
 */
public class AccountMapper {

    private AccountMapper() {}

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
            account.getCreatedAt()
        );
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
            account.getCreatedAt()
        );
    }
}
```

### 8.2 Create `backend/src/main/java/de/fhaachen/banking/mapper/TransactionMapper.java`

```java
package de.fhaachen.banking.mapper;

import de.fhaachen.banking.dto.CreateTransactionRequest;
import de.fhaachen.banking.dto.TransactionDTO;
import de.fhaachen.banking.entity.*;

/**
 * Mapper for converting between Transaction entities and DTOs.
 */
public class TransactionMapper {

    private TransactionMapper() {}

    /**
     * Convert Transaction entity to DTO.
     */
    public static TransactionDTO toDTO(Transaction transaction) {
        String type;
        Double incomingInterest = null;
        Double outgoingInterest = null;
        String sender = null;
        String recipient = null;

        if (transaction instanceof Payment payment) {
            type = "PAYMENT";
            incomingInterest = payment.getIncomingInterest();
            outgoingInterest = payment.getOutgoingInterest();
        } else if (transaction instanceof IncomingTransfer transfer) {
            type = "INCOMING_TRANSFER";
            sender = transfer.getSender();
            recipient = transfer.getRecipient();
        } else if (transaction instanceof OutgoingTransfer transfer) {
            type = "OUTGOING_TRANSFER";
            sender = transfer.getSender();
            recipient = transfer.getRecipient();
        } else if (transaction instanceof Transfer transfer) {
            type = "TRANSFER";
            sender = transfer.getSender();
            recipient = transfer.getRecipient();
        } else {
            type = "UNKNOWN";
        }

        return new TransactionDTO(
            transaction.getId(),
            type,
            transaction.getDate(),
            transaction.getAmount(),
            transaction.calculate(),
            transaction.getDescription(),
            incomingInterest,
            outgoingInterest,
            sender,
            recipient,
            transaction.getCreatedAt()
        );
    }

    /**
     * Create Transaction entity from request DTO.
     */
    public static Transaction fromRequest(CreateTransactionRequest request) {
        return switch (request.type()) {
            case PAYMENT -> new Payment(
                request.date(),
                request.amount(),
                request.description()
            );
            case INCOMING_TRANSFER -> new IncomingTransfer(
                request.date(),
                request.amount(),
                request.description(),
                request.sender(),
                request.recipient()
            );
            case OUTGOING_TRANSFER -> new OutgoingTransfer(
                request.date(),
                request.amount(),
                request.description(),
                request.sender(),
                request.recipient()
            );
        };
    }
}
```

### 8.3 Create `backend/src/main/java/de/fhaachen/banking/service/BankService.java`

```java
package de.fhaachen.banking.service;

import de.fhaachen.banking.dto.*;
import java.util.List;

/**
 * Service interface for banking operations.
 *
 * Adapted from original Bank.java interface.
 */
public interface BankService {

    // ==================== Account Operations ====================

    /**
     * Creates a new account with the given name.
     * @throws AccountAlreadyExistsException if account name is taken
     */
    AccountDTO createAccount(String name);

    /**
     * Retrieves account by ID.
     * @throws AccountDoesNotExistException if account not found
     */
    AccountDTO getAccount(Long id);

    /**
     * Retrieves account by name.
     * @throws AccountDoesNotExistException if account not found
     */
    AccountDTO getAccountByName(String name);

    /**
     * Retrieves all accounts.
     */
    List<AccountDTO> getAllAccounts();

    /**
     * Deletes account by ID.
     * @throws AccountDoesNotExistException if account not found
     */
    void deleteAccount(Long id);

    // ==================== Transaction Operations ====================

    /**
     * Adds a transaction to an account.
     * For payments, bank interest rates are automatically applied.
     */
    TransactionDTO addTransaction(Long accountId, CreateTransactionRequest request);

    /**
     * Removes a transaction from an account.
     */
    void removeTransaction(Long accountId, Long transactionId);

    /**
     * Checks if a transaction exists in an account.
     */
    boolean containsTransaction(Long accountId, Long transactionId);

    // ==================== Balance & Queries ====================

    /**
     * Calculates the current balance for an account.
     * Sum of all transaction.calculate() values.
     */
    double getAccountBalance(Long accountId);

    /**
     * Retrieves all transactions for an account.
     */
    List<TransactionDTO> getTransactions(Long accountId);

    /**
     * Retrieves transactions sorted by calculated amount.
     * @param ascending true for ascending, false for descending
     */
    List<TransactionDTO> getTransactionsSorted(Long accountId, boolean ascending);

    /**
     * Retrieves transactions filtered by sign.
     * @param positive true for positive amounts, false for negative
     */
    List<TransactionDTO> getTransactionsByType(Long accountId, boolean positive);
}
```

### 8.4 Create `backend/src/main/java/de/fhaachen/banking/service/BankServiceImpl.java`

```java
package de.fhaachen.banking.service;

import de.fhaachen.banking.dto.*;
import de.fhaachen.banking.entity.*;
import de.fhaachen.banking.exception.*;
import de.fhaachen.banking.mapper.*;
import de.fhaachen.banking.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of BankService.
 *
 * Business logic preserved from original PrivateBank.java:
 * - Auto-apply bank interest rates to payments
 * - Balance = sum of all transaction.calculate() values
 * - Sorting and filtering transactions
 */
@Service
@Transactional
public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditClient auditClient;

    /**
     * Bank's incoming interest rate (applied to deposits).
     * Preserved from PrivateBank: default 0.05 (5%)
     */
    @Value("${bank.incoming-interest:0.05}")
    private double incomingInterest;

    /**
     * Bank's outgoing interest rate (applied to withdrawals).
     * Preserved from PrivateBank: default 0.10 (10%)
     */
    @Value("${bank.outgoing-interest:0.10}")
    private double outgoingInterest;

    public BankServiceImpl(AccountRepository accountRepository,
                           TransactionRepository transactionRepository,
                           AuditClient auditClient) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.auditClient = auditClient;
    }

    // ==================== Account Operations ====================

    @Override
    public AccountDTO createAccount(String name) {
        // Check if account exists (from PrivateBank.createAccount)
        if (accountRepository.existsByName(name)) {
            throw new AccountAlreadyExistsException(name);
        }

        Account account = new Account(name);
        account = accountRepository.save(account);

        // Emit audit event
        auditClient.emitAccountCreated(account.getId(), name);

        return AccountMapper.toDTO(account, 0.0);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDTO getAccount(Long id) {
        Account account = accountRepository.findByIdWithTransactions(id)
            .orElseThrow(() -> new AccountDoesNotExistException(id));
        return AccountMapper.toDTO(account);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDTO getAccountByName(String name) {
        Account account = accountRepository.findByNameWithTransactions(name)
            .orElseThrow(() -> new AccountDoesNotExistException(name));
        return AccountMapper.toDTO(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream()
            .map(account -> {
                double balance = getAccountBalanceInternal(account);
                return AccountMapper.toDTO(account, balance);
            })
            .collect(Collectors.toList());
    }

    @Override
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new AccountDoesNotExistException(id));

        String accountName = account.getName();
        accountRepository.delete(account);

        // Emit audit event
        auditClient.emitAccountDeleted(id, accountName);
    }

    // ==================== Transaction Operations ====================

    @Override
    public TransactionDTO addTransaction(Long accountId, CreateTransactionRequest request) {
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new AccountDoesNotExistException(accountId));

        // Create transaction from request
        Transaction transaction = TransactionMapper.fromRequest(request);

        // Apply bank interest rates for payments
        // Preserved from PrivateBank.addTransaction:
        // "need to change the interest rates according to the privatebank"
        if (transaction instanceof Payment payment) {
            payment.setIncomingInterest(this.incomingInterest);
            payment.setOutgoingInterest(this.outgoingInterest);
        }

        // Set account relationship
        transaction.setAccount(account);
        transaction = transactionRepository.save(transaction);

        // Emit audit event
        auditClient.emitTransactionAdded(
            accountId,
            transaction.getId(),
            transaction.calculate()
        );

        return TransactionMapper.toDTO(transaction);
    }

    @Override
    public void removeTransaction(Long accountId, Long transactionId) {
        // Verify account exists
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        // Verify transaction exists in account
        if (!transactionRepository.existsByIdAndAccountId(transactionId, accountId)) {
            throw new TransactionDoesNotExistException(transactionId);
        }

        Transaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new TransactionDoesNotExistException(transactionId));

        double amount = transaction.calculate();
        transactionRepository.deleteById(transactionId);

        // Emit audit event
        auditClient.emitTransactionRemoved(accountId, transactionId, amount);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean containsTransaction(Long accountId, Long transactionId) {
        return transactionRepository.existsByIdAndAccountId(transactionId, accountId);
    }

    // ==================== Balance & Queries ====================

    @Override
    @Transactional(readOnly = true)
    public double getAccountBalance(Long accountId) {
        Account account = accountRepository.findByIdWithTransactions(accountId)
            .orElseThrow(() -> new AccountDoesNotExistException(accountId));
        return getAccountBalanceInternal(account);
    }

    /**
     * Internal method to calculate balance.
     * Preserved from PrivateBank.getAccountBalance:
     * Sum of all transaction.calculate() values.
     */
    private double getAccountBalanceInternal(Account account) {
        return account.getTransactions().stream()
            .mapToDouble(Transaction::calculate)
            .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactions(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        return transactionRepository.findByAccountIdOrderByDateDesc(accountId).stream()
            .map(TransactionMapper::toDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsSorted(Long accountId, boolean ascending) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        List<Transaction> transactions = transactionRepository.findByAccountId(accountId);

        // Sort by calculated amount
        // Preserved from PrivateBank.getTransactionsSorted
        Comparator<Transaction> comparator = Comparator.comparingDouble(Transaction::calculate);
        if (!ascending) {
            comparator = comparator.reversed();
        }

        return transactions.stream()
            .sorted(comparator)
            .map(TransactionMapper::toDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByType(Long accountId, boolean positive) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        // Filter by calculated amount sign
        // Preserved from PrivateBank.getTransactionsByType:
        // "if (positive && t.calculate() > 0 || !positive && t.calculate() < 0)"
        return transactionRepository.findByAccountId(accountId).stream()
            .filter(t -> positive ? t.calculate() > 0 : t.calculate() < 0)
            .map(TransactionMapper::toDTO)
            .collect(Collectors.toList());
    }
}
```

### 8.5 Create `backend/src/main/java/de/fhaachen/banking/service/AuditClient.java`

```java
package de.fhaachen.banking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Client for communicating with the NodeJS audit microservice.
 *
 * Sends audit events asynchronously to avoid blocking main operations.
 */
@Service
public class AuditClient {

    private static final Logger log = LoggerFactory.getLogger(AuditClient.class);

    private final RestTemplate restTemplate;

    @Value("${audit.service.url:http://localhost:3000}")
    private String auditServiceUrl;

    @Value("${audit.service.enabled:true}")
    private boolean auditEnabled;

    public AuditClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Emits an account created event.
     */
    @Async
    public void emitAccountCreated(Long accountId, String accountName) {
        emitEvent("ACCOUNT_CREATED", Map.of(
            "accountId", accountId,
            "accountName", accountName
        ));
    }

    /**
     * Emits an account deleted event.
     */
    @Async
    public void emitAccountDeleted(Long accountId, String accountName) {
        emitEvent("ACCOUNT_DELETED", Map.of(
            "accountId", accountId,
            "accountName", accountName
        ));
    }

    /**
     * Emits a transaction added event.
     */
    @Async
    public void emitTransactionAdded(Long accountId, Long transactionId, double amount) {
        emitEvent("TRANSACTION_ADDED", Map.of(
            "accountId", accountId,
            "transactionId", transactionId,
            "amount", amount
        ));
    }

    /**
     * Emits a transaction removed event.
     */
    @Async
    public void emitTransactionRemoved(Long accountId, Long transactionId, double amount) {
        emitEvent("TRANSACTION_REMOVED", Map.of(
            "accountId", accountId,
            "transactionId", transactionId,
            "amount", amount
        ));
    }

    /**
     * Sends an event to the audit service.
     * Failures are logged but don't affect the main operation.
     */
    private void emitEvent(String eventType, Map<String, Object> details) {
        if (!auditEnabled) {
            return;
        }

        try {
            Map<String, Object> event = new HashMap<>(details);
            event.put("eventType", eventType);
            event.put("timestamp", LocalDateTime.now().toString());

            restTemplate.postForEntity(
                auditServiceUrl + "/audit/events",
                event,
                Void.class
            );

            log.debug("Audit event emitted: {}", eventType);
        } catch (Exception e) {
            // Log but don't fail - audit is non-critical
            log.warn("Failed to emit audit event {}: {}", eventType, e.getMessage());
        }
    }
}
```

---

## 9. Phase 6: REST Controllers

### 9.1 Create `backend/src/main/java/de/fhaachen/banking/controller/AccountController.java`

```java
package de.fhaachen.banking.controller;

import de.fhaachen.banking.dto.*;
import de.fhaachen.banking.service.BankService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for account operations.
 *
 * Endpoints:
 * - GET    /api/accounts         - List all accounts
 * - POST   /api/accounts         - Create account
 * - GET    /api/accounts/{id}    - Get account by ID
 * - DELETE /api/accounts/{id}    - Delete account
 * - GET    /api/accounts/{id}/balance - Get account balance
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final BankService bankService;

    public AccountController(BankService bankService) {
        this.bankService = bankService;
    }

    /**
     * GET /api/accounts
     * Returns all accounts with their balances.
     */
    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        List<AccountDTO> accounts = bankService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    /**
     * POST /api/accounts
     * Creates a new account.
     */
    @PostMapping
    public ResponseEntity<AccountDTO> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        AccountDTO account = bankService.createAccount(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    /**
     * GET /api/accounts/{id}
     * Returns account details with balance and transaction count.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccount(@PathVariable Long id) {
        AccountDTO account = bankService.getAccount(id);
        return ResponseEntity.ok(account);
    }

    /**
     * DELETE /api/accounts/{id}
     * Deletes an account and all its transactions.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        bankService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/accounts/{id}/balance
     * Returns just the account balance.
     */
    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable Long id) {
        double balance = bankService.getAccountBalance(id);
        return ResponseEntity.ok(new BalanceResponse(balance));
    }
}
```

### 9.2 Create `backend/src/main/java/de/fhaachen/banking/controller/TransactionController.java`

```java
package de.fhaachen.banking.controller;

import de.fhaachen.banking.dto.*;
import de.fhaachen.banking.service.BankService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for transaction operations.
 *
 * Endpoints:
 * - GET    /api/accounts/{id}/transactions          - List transactions
 * - POST   /api/accounts/{id}/transactions          - Add transaction
 * - DELETE /api/accounts/{id}/transactions/{txId}   - Remove transaction
 */
@RestController
@RequestMapping("/api/accounts/{accountId}/transactions")
public class TransactionController {

    private final BankService bankService;

    public TransactionController(BankService bankService) {
        this.bankService = bankService;
    }

    /**
     * GET /api/accounts/{accountId}/transactions
     * Returns transactions with optional sorting and filtering.
     *
     * Query parameters:
     * - sort: "amount_asc", "amount_desc" (default: by date desc)
     * - filter: "positive", "negative" (default: all)
     */
    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getTransactions(
            @PathVariable Long accountId,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String filter) {

        List<TransactionDTO> transactions;

        if (filter != null) {
            // Filter by positive/negative
            boolean positive = filter.equalsIgnoreCase("positive");
            transactions = bankService.getTransactionsByType(accountId, positive);
        } else if (sort != null && sort.contains("amount")) {
            // Sort by calculated amount
            boolean ascending = sort.endsWith("asc");
            transactions = bankService.getTransactionsSorted(accountId, ascending);
        } else {
            // Default: all transactions, sorted by date
            transactions = bankService.getTransactions(accountId);
        }

        return ResponseEntity.ok(transactions);
    }

    /**
     * POST /api/accounts/{accountId}/transactions
     * Adds a new transaction to the account.
     * For payments, bank interest rates are automatically applied.
     */
    @PostMapping
    public ResponseEntity<TransactionDTO> addTransaction(
            @PathVariable Long accountId,
            @Valid @RequestBody CreateTransactionRequest request) {
        TransactionDTO transaction = bankService.addTransaction(accountId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    /**
     * DELETE /api/accounts/{accountId}/transactions/{transactionId}
     * Removes a transaction from the account.
     */
    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> removeTransaction(
            @PathVariable Long accountId,
            @PathVariable Long transactionId) {
        bankService.removeTransaction(accountId, transactionId);
        return ResponseEntity.noContent().build();
    }
}
```

### 9.3 Create `backend/src/main/java/de/fhaachen/banking/controller/AuditController.java`

```java
package de.fhaachen.banking.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

/**
 * REST controller for audit operations.
 * Proxies requests to the NodeJS audit service.
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final RestTemplate restTemplate;

    @Value("${audit.service.url:http://localhost:3000}")
    private String auditServiceUrl;

    public AuditController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * GET /api/audit/events
     * Proxies to NodeJS audit service.
     *
     * Query parameters:
     * - accountId: Filter by account ID
     * - from: Filter from date (ISO 8601)
     * - to: Filter to date (ISO 8601)
     */
    @GetMapping("/events")
    public ResponseEntity<Object> getAuditEvents(
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {

        StringBuilder url = new StringBuilder(auditServiceUrl + "/audit/events?");
        if (accountId != null) url.append("accountId=").append(accountId).append("&");
        if (from != null) url.append("from=").append(from).append("&");
        if (to != null) url.append("to=").append(to).append("&");

        try {
            Object events = restTemplate.getForObject(url.toString(), Object.class);
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
    }
}
```

---

## 10. Phase 7: Exception Handling

### 10.1 Create Exception Classes

Create these files in `backend/src/main/java/de/fhaachen/banking/exception/`:

**AccountAlreadyExistsException.java**

```java
package de.fhaachen.banking.exception;

public class AccountAlreadyExistsException extends RuntimeException {
    public AccountAlreadyExistsException(String name) {
        super("Account already exists: " + name);
    }
}
```

**AccountDoesNotExistException.java**

```java
package de.fhaachen.banking.exception;

public class AccountDoesNotExistException extends RuntimeException {
    public AccountDoesNotExistException(Long id) {
        super("Account not found with ID: " + id);
    }

    public AccountDoesNotExistException(String name) {
        super("Account not found: " + name);
    }
}
```

**TransactionAlreadyExistsException.java**

```java
package de.fhaachen.banking.exception;

public class TransactionAlreadyExistsException extends RuntimeException {
    public TransactionAlreadyExistsException() {
        super("Transaction already exists");
    }
}
```

**TransactionDoesNotExistException.java**

```java
package de.fhaachen.banking.exception;

public class TransactionDoesNotExistException extends RuntimeException {
    public TransactionDoesNotExistException(Long id) {
        super("Transaction not found with ID: " + id);
    }
}
```

**TransactionAttributeException.java**

```java
package de.fhaachen.banking.exception;

public class TransactionAttributeException extends RuntimeException {
    public TransactionAttributeException(String message) {
        super("Invalid transaction attribute: " + message);
    }
}
```

### 10.2 Create `backend/src/main/java/de/fhaachen/banking/exception/GlobalExceptionHandler.java`

```java
package de.fhaachen.banking.exception;

import de.fhaachen.banking.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Global exception handler for REST API.
 * Converts exceptions to standardized error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccountAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAccountAlreadyExists(
            AccountAlreadyExistsException ex) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(new ErrorResponse("ACCOUNT_EXISTS", ex.getMessage()));
    }

    @ExceptionHandler(AccountDoesNotExistException.class)
    public ResponseEntity<ErrorResponse> handleAccountNotFound(
            AccountDoesNotExistException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("ACCOUNT_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(TransactionAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleTransactionExists(
            TransactionAlreadyExistsException ex) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(new ErrorResponse("TRANSACTION_EXISTS", ex.getMessage()));
    }

    @ExceptionHandler(TransactionDoesNotExistException.class)
    public ResponseEntity<ErrorResponse> handleTransactionNotFound(
            TransactionDoesNotExistException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("TRANSACTION_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(TransactionAttributeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAttributes(
            TransactionAttributeException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("INVALID_TRANSACTION", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("INVALID_ARGUMENT", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .collect(Collectors.joining(", "));
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("VALIDATION_ERROR", message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred"));
    }
}
```

---

## 11. Phase 8: NodeJS Audit Service

### 11.1 Create `audit-service/package.json`

```json
{
  "name": "audit-service",
  "version": "1.0.0",
  "description": "Audit microservice for Bank Ledger Platform",
  "main": "src/index.js",
  "scripts": {
    "start": "node src/index.js",
    "dev": "nodemon src/index.js"
  },
  "dependencies": {
    "cors": "^2.8.5",
    "express": "^4.18.2",
    "uuid": "^9.0.1"
  },
  "devDependencies": {
    "nodemon": "^3.0.2"
  }
}
```

### 11.2 Create `audit-service/src/index.js`

```javascript
const express = require("express");
const cors = require("cors");
const auditRoutes = require("./routes/audit.routes");

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors());
app.use(express.json());

// Routes
app.use("/audit", auditRoutes);

// Health check
app.get("/health", (req, res) => {
  res.json({ status: "healthy", service: "audit-service" });
});

// Start server
app.listen(PORT, () => {
  console.log(`Audit service running on http://localhost:${PORT}`);
  console.log(`Endpoints:`);
  console.log(`  POST /audit/events - Create audit event`);
  console.log(`  GET  /audit/events - Query audit events`);
});
```

### 11.3 Create `audit-service/src/routes/audit.routes.js`

```javascript
const express = require("express");
const router = express.Router();
const auditService = require("../services/audit.service");

/**
 * POST /audit/events
 * Create a new audit event.
 *
 * Request body:
 * {
 *   eventType: "ACCOUNT_CREATED" | "ACCOUNT_DELETED" | "TRANSACTION_ADDED" | "TRANSACTION_REMOVED",
 *   accountId: number,
 *   accountName?: string,
 *   transactionId?: number,
 *   amount?: number,
 *   timestamp: string
 * }
 */
router.post("/events", async (req, res) => {
  try {
    const event = await auditService.createEvent(req.body);
    res.status(201).json(event);
  } catch (error) {
    console.error("Error creating event:", error);
    res.status(500).json({ error: error.message });
  }
});

/**
 * GET /audit/events
 * Query audit events with optional filters.
 *
 * Query parameters:
 * - accountId: Filter by account ID
 * - from: Filter events from this date (ISO 8601)
 * - to: Filter events until this date (ISO 8601)
 * - eventType: Filter by event type
 */
router.get("/events", async (req, res) => {
  try {
    const { accountId, from, to, eventType } = req.query;
    const events = await auditService.getEvents({
      accountId: accountId ? parseInt(accountId) : null,
      from,
      to,
      eventType,
    });
    res.json(events);
  } catch (error) {
    console.error("Error fetching events:", error);
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;
```

### 11.4 Create `audit-service/src/services/audit.service.js`

```javascript
const storage = require("../storage/file-storage");

/**
 * Audit service - business logic for audit events.
 */
const auditService = {
  /**
   * Creates a new audit event.
   */
  async createEvent(eventData) {
    // Validate required fields
    if (!eventData.eventType) {
      throw new Error("eventType is required");
    }

    const event = {
      eventType: eventData.eventType,
      accountId: eventData.accountId,
      accountName: eventData.accountName,
      transactionId: eventData.transactionId,
      amount: eventData.amount,
      details: eventData.details || {},
      timestamp: eventData.timestamp || new Date().toISOString(),
    };

    return await storage.addEvent(event);
  },

  /**
   * Retrieves events with optional filters.
   */
  async getEvents(filters) {
    return await storage.getEvents(filters);
  },
};

module.exports = auditService;
```

### 11.5 Create `audit-service/src/storage/file-storage.js`

```javascript
const fs = require("fs").promises;
const path = require("path");
const { v4: uuidv4 } = require("uuid");

const DATA_FILE = path.join(__dirname, "../../data/events.json");

/**
 * File-based storage for audit events.
 * Stores events in a JSON file.
 */
const fileStorage = {
  /**
   * Loads all events from the file.
   */
  async loadEvents() {
    try {
      const data = await fs.readFile(DATA_FILE, "utf8");
      return JSON.parse(data);
    } catch (error) {
      // File doesn't exist or is empty
      return [];
    }
  },

  /**
   * Saves all events to the file.
   */
  async saveEvents(events) {
    await fs.writeFile(DATA_FILE, JSON.stringify(events, null, 2));
  },

  /**
   * Adds a new event.
   */
  async addEvent(eventData) {
    const events = await this.loadEvents();

    const event = {
      id: uuidv4(),
      ...eventData,
      createdAt: new Date().toISOString(),
    };

    events.push(event);
    await this.saveEvents(events);

    console.log(`Audit event created: ${event.eventType} (${event.id})`);
    return event;
  },

  /**
   * Retrieves events with optional filters.
   */
  async getEvents(filters = {}) {
    let events = await this.loadEvents();

    // Filter by accountId
    if (filters.accountId) {
      events = events.filter((e) => e.accountId === filters.accountId);
    }

    // Filter by eventType
    if (filters.eventType) {
      events = events.filter((e) => e.eventType === filters.eventType);
    }

    // Filter by date range
    if (filters.from) {
      const fromDate = new Date(filters.from);
      events = events.filter((e) => new Date(e.timestamp) >= fromDate);
    }

    if (filters.to) {
      const toDate = new Date(filters.to);
      events = events.filter((e) => new Date(e.timestamp) <= toDate);
    }

    // Sort by timestamp descending (newest first)
    events.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));

    return events;
  },
};

module.exports = fileStorage;
```

### 11.6 Create `audit-service/data/events.json`

```json
[]
```

### 11.7 Run Audit Service

```bash
cd audit-service
npm install
npm start
```

---

## 12. Phase 9: Angular Frontend

### 12.1 Create Angular Project

```bash
cd bank-ledger-platform
ng new frontend --routing --style=scss --skip-git
cd frontend
```

### 12.2 Install Dependencies

```bash
npm install @angular/material @angular/cdk
ng add @angular/material
```

### 12.3 Create Core Services

**Create `frontend/src/app/core/services/account.service.ts`**

```typescript
import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { environment } from "../../../environments/environment";

export interface Account {
  id: number;
  name: string;
  balance: number;
  transactionCount: number;
  createdAt: string;
}

export interface CreateAccountRequest {
  name: string;
}

@Injectable({
  providedIn: "root",
})
export class AccountService {
  private apiUrl = `${environment.apiUrl}/accounts`;

  constructor(private http: HttpClient) {}

  getAllAccounts(): Observable<Account[]> {
    return this.http.get<Account[]>(this.apiUrl);
  }

  getAccount(id: number): Observable<Account> {
    return this.http.get<Account>(`${this.apiUrl}/${id}`);
  }

  createAccount(name: string): Observable<Account> {
    return this.http.post<Account>(this.apiUrl, { name });
  }

  deleteAccount(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getBalance(id: number): Observable<{ balance: number }> {
    return this.http.get<{ balance: number }>(`${this.apiUrl}/${id}/balance`);
  }
}
```

**Create `frontend/src/app/core/services/transaction.service.ts`**

```typescript
import { Injectable } from "@angular/core";
import { HttpClient, HttpParams } from "@angular/common/http";
import { Observable } from "rxjs";
import { environment } from "../../../environments/environment";

export type TransactionType =
  | "PAYMENT"
  | "INCOMING_TRANSFER"
  | "OUTGOING_TRANSFER";

export interface Transaction {
  id: number;
  type: TransactionType;
  date: string;
  amount: number;
  calculatedAmount: number;
  description: string;
  incomingInterest?: number;
  outgoingInterest?: number;
  sender?: string;
  recipient?: string;
  createdAt: string;
}

export interface CreateTransactionRequest {
  type: TransactionType;
  date: string;
  amount: number;
  description?: string;
  sender?: string;
  recipient?: string;
}

@Injectable({
  providedIn: "root",
})
export class TransactionService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getTransactions(
    accountId: number,
    sort?: string,
    filter?: string,
  ): Observable<Transaction[]> {
    let params = new HttpParams();
    if (sort) params = params.set("sort", sort);
    if (filter) params = params.set("filter", filter);

    return this.http.get<Transaction[]>(
      `${this.apiUrl}/accounts/${accountId}/transactions`,
      { params },
    );
  }

  addTransaction(
    accountId: number,
    transaction: CreateTransactionRequest,
  ): Observable<Transaction> {
    return this.http.post<Transaction>(
      `${this.apiUrl}/accounts/${accountId}/transactions`,
      transaction,
    );
  }

  removeTransaction(
    accountId: number,
    transactionId: number,
  ): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/accounts/${accountId}/transactions/${transactionId}`,
    );
  }
}
```

**Create `frontend/src/app/core/services/audit.service.ts`**

```typescript
import { Injectable } from "@angular/core";
import { HttpClient, HttpParams } from "@angular/common/http";
import { Observable } from "rxjs";
import { environment } from "../../../environments/environment";

export interface AuditEvent {
  id: string;
  eventType: string;
  accountId: number;
  accountName?: string;
  transactionId?: number;
  amount?: number;
  timestamp: string;
}

@Injectable({
  providedIn: "root",
})
export class AuditService {
  private apiUrl = `${environment.apiUrl}/audit`;

  constructor(private http: HttpClient) {}

  getEvents(
    accountId?: number,
    from?: string,
    to?: string,
  ): Observable<AuditEvent[]> {
    let params = new HttpParams();
    if (accountId) params = params.set("accountId", accountId.toString());
    if (from) params = params.set("from", from);
    if (to) params = params.set("to", to);

    return this.http.get<AuditEvent[]>(`${this.apiUrl}/events`, { params });
  }
}
```

### 12.4 Update `frontend/src/environments/environment.ts`

```typescript
export const environment = {
  production: false,
  apiUrl: "http://localhost:8080/api",
};
```

### 12.5 Create Account List Component

```bash
ng generate component features/accounts/account-list
```

**Update `frontend/src/app/features/accounts/account-list/account-list.component.ts`**

```typescript
import { Component, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { RouterModule } from "@angular/router";
import { MatCardModule } from "@angular/material/card";
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { MatDialog, MatDialogModule } from "@angular/material/dialog";
import { MatSnackBar, MatSnackBarModule } from "@angular/material/snack-bar";
import {
  AccountService,
  Account,
} from "../../../core/services/account.service";

@Component({
  selector: "app-account-list",
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule,
    MatSnackBarModule,
  ],
  template: `
    <div class="container">
      <h1>Private Bank</h1>
      <p class="subtitle">Manage accounts and transactions</p>

      <div class="accounts-grid">
        <mat-card *ngFor="let account of accounts" class="account-card">
          <mat-card-header>
            <mat-card-title>{{ account.name }}</mat-card-title>
          </mat-card-header>
          <mat-card-content>
            <p
              class="balance"
              [class.positive]="account.balance >= 0"
              [class.negative]="account.balance < 0"
            >
              {{ account.balance | currency: "EUR" }}
            </p>
            <p class="transactions">
              {{ account.transactionCount }} transactions
            </p>
          </mat-card-content>
          <mat-card-actions>
            <button mat-button [routerLink]="['/accounts', account.id]">
              VIEW
            </button>
            <button mat-button color="warn" (click)="deleteAccount(account)">
              DELETE
            </button>
          </mat-card-actions>
        </mat-card>

        <mat-card class="add-card" (click)="openNewAccountDialog()">
          <mat-icon>add</mat-icon>
          <span>New Account</span>
        </mat-card>
      </div>
    </div>
  `,
  styles: [
    `
      .container {
        padding: 24px;
        max-width: 1200px;
        margin: 0 auto;
      }
      h1 {
        margin: 0;
        font-size: 32px;
      }
      .subtitle {
        color: #666;
        margin-bottom: 24px;
      }
      .accounts-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 16px;
      }
      .account-card {
        cursor: pointer;
      }
      .balance {
        font-size: 24px;
        font-weight: 500;
        margin: 16px 0;
      }
      .balance.positive {
        color: #4caf50;
      }
      .balance.negative {
        color: #f44336;
      }
      .transactions {
        color: #666;
      }
      .add-card {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        min-height: 150px;
        cursor: pointer;
        border: 2px dashed #ccc;
      }
      .add-card:hover {
        border-color: #1976d2;
      }
      .add-card mat-icon {
        font-size: 48px;
        width: 48px;
        height: 48px;
        color: #666;
      }
    `,
  ],
})
export class AccountListComponent implements OnInit {
  accounts: Account[] = [];

  constructor(
    private accountService: AccountService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar,
  ) {}

  ngOnInit() {
    this.loadAccounts();
  }

  loadAccounts() {
    this.accountService.getAllAccounts().subscribe({
      next: (accounts) => (this.accounts = accounts),
      error: (err) =>
        this.snackBar.open("Failed to load accounts", "Close", {
          duration: 3000,
        }),
    });
  }

  openNewAccountDialog() {
    const name = prompt("Enter account name:");
    if (name) {
      this.accountService.createAccount(name).subscribe({
        next: () => {
          this.loadAccounts();
          this.snackBar.open("Account created", "Close", { duration: 3000 });
        },
        error: (err) =>
          this.snackBar.open(
            err.error?.message || "Failed to create account",
            "Close",
            { duration: 3000 },
          ),
      });
    }
  }

  deleteAccount(account: Account) {
    if (confirm(`Delete account "${account.name}"?`)) {
      this.accountService.deleteAccount(account.id).subscribe({
        next: () => {
          this.loadAccounts();
          this.snackBar.open("Account deleted", "Close", { duration: 3000 });
        },
        error: (err) =>
          this.snackBar.open("Failed to delete account", "Close", {
            duration: 3000,
          }),
      });
    }
  }
}
```

### 12.6 Update Routing

**Update `frontend/src/app/app.routes.ts`**

```typescript
import { Routes } from "@angular/router";

export const routes: Routes = [
  { path: "", redirectTo: "/accounts", pathMatch: "full" },
  {
    path: "accounts",
    loadComponent: () =>
      import("./features/accounts/account-list/account-list.component").then(
        (m) => m.AccountListComponent,
      ),
  },
  {
    path: "accounts/:id",
    loadComponent: () =>
      import("./features/accounts/account-detail/account-detail.component").then(
        (m) => m.AccountDetailComponent,
      ),
  },
  {
    path: "audit",
    loadComponent: () =>
      import("./features/audit/audit-log/audit-log.component").then(
        (m) => m.AuditLogComponent,
      ),
  },
];
```

### 12.7 Configure HttpClient

**Update `frontend/src/app/app.config.ts`**

```typescript
import { ApplicationConfig } from "@angular/core";
import { provideRouter } from "@angular/router";
import { provideHttpClient } from "@angular/common/http";
import { provideAnimations } from "@angular/platform-browser/animations";
import { routes } from "./app.routes";

export const appConfig: ApplicationConfig = {
  providers: [provideRouter(routes), provideHttpClient(), provideAnimations()],
};
```

---

## 13. Phase 10: Testing & Verification

### 13.1 Run Backend

```bash
cd backend
mvn spring-boot:run
```

**Verify:**

- Open http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/bankdb`
- Connect and verify tables exist

### 13.2 Run Audit Service

```bash
cd audit-service
npm start
```

**Verify:**

```bash
curl http://localhost:3000/health
```

### 13.3 Run Frontend

```bash
cd frontend
ng serve
```

**Verify:**

- Open http://localhost:4200
- Create an account
- Add transactions
- Check audit log

### 13.4 Test API Endpoints

```bash
# Create account
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"name": "Test Account"}'

# List accounts
curl http://localhost:8080/api/accounts

# Add payment
curl -X POST http://localhost:8080/api/accounts/1/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "PAYMENT",
    "date": "2024-01-15",
    "amount": 1000,
    "description": "Initial deposit"
  }'

# Add outgoing transfer
curl -X POST http://localhost:8080/api/accounts/1/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "OUTGOING_TRANSFER",
    "date": "2024-01-16",
    "amount": 200,
    "description": "Transfer to Bob",
    "sender": "Test Account",
    "recipient": "Bob"
  }'

# Get transactions
curl http://localhost:8080/api/accounts/1/transactions

# Get balance
curl http://localhost:8080/api/accounts/1/balance

# Get audit events
curl http://localhost:8080/api/audit/events
```

### 13.5 Verify Business Logic

Test that the following business rules are preserved:

1. **Payment interest calculation:**
   - Deposit of 1000 with 5% incoming interest = 950 (1000 - 50)
   - Withdrawal of -500 with 10% outgoing interest = -550 (-500 + (-50))

2. **Transfer direction:**
   - IncomingTransfer returns positive amount
   - OutgoingTransfer returns negative amount

3. **Balance calculation:**
   - Sum of all transaction.calculate() values

---

## 14. Interview Talking Points

### Hibernate/JPA Topics

1. **JOINED Inheritance Strategy**
   - Each class in hierarchy has its own table
   - Common fields in parent table, specific fields in child tables
   - Pros: Normalized, no null columns
   - Cons: Requires joins for polymorphic queries

2. **Lazy vs Eager Fetching**
   - `@OneToMany(fetch = FetchType.LAZY)` - transactions loaded on demand
   - Use `@Query` with `JOIN FETCH` when needed eagerly
   - Prevents N+1 query problem

3. **CascadeType.ALL with orphanRemoval**
   - Operations cascade from Account to Transactions
   - `orphanRemoval = true` - removing from collection deletes from DB
   - Simplifies account deletion

4. **Persistence Context & Dirty Checking**
   - Hibernate tracks entity changes automatically
   - No explicit save needed for managed entities
   - Flush happens at transaction commit

### Architecture Topics

1. **DTO vs Entity Separation**
   - Entities for persistence, DTOs for API
   - Prevents exposing internal structure
   - Allows API evolution independent of schema

2. **@RestControllerAdvice for Exception Handling**
   - Centralized error handling
   - Consistent error response format
   - Separation of concerns

3. **Microservice Communication**
   - Async audit events (fire-and-forget)
   - RestTemplate for synchronous calls
   - Resilience: audit failure doesn't break main flow

4. **Transactional Boundaries**
   - `@Transactional` on service methods
   - Read-only transactions for queries
   - Proper rollback on exceptions

---

## Appendix: Quick Reference

### Start All Services

```bash
# Terminal 1: Backend
cd backend && mvn spring-boot:run

# Terminal 2: Audit Service
cd audit-service && npm start

# Terminal 3: Frontend
cd frontend && ng serve
```

### URLs

| Service       | URL                              |
| ------------- | -------------------------------- |
| Angular App   | http://localhost:4200            |
| Spring API    | http://localhost:8080/api        |
| H2 Console    | http://localhost:8080/h2-console |
| Audit Service | http://localhost:3000            |

### API Summary

| Method | Endpoint                               | Description        |
| ------ | -------------------------------------- | ------------------ |
| GET    | /api/accounts                          | List accounts      |
| POST   | /api/accounts                          | Create account     |
| GET    | /api/accounts/{id}                     | Get account        |
| DELETE | /api/accounts/{id}                     | Delete account     |
| GET    | /api/accounts/{id}/transactions        | List transactions  |
| POST   | /api/accounts/{id}/transactions        | Add transaction    |
| DELETE | /api/accounts/{id}/transactions/{txId} | Remove transaction |
| GET    | /api/audit/events                      | Get audit events   |

---

**End of Implementation Guide**
