package com.Bruis3r.banking.service;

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
                "accountName", accountName));
    }

    /**
     * Emits an account deleted event.
     */
    @Async
    public void emitAccountDeleted(Long accountId, String accountName) {
        emitEvent("ACCOUNT_DELETED", Map.of(
                "accountId", accountId,
                "accountName", accountName));
    }

    /**
     * Emits a transaction added event.
     */
    @Async
    public void emitTransactionAdded(Long accountId, Long transactionId, double amount) {
        emitEvent("TRANSACTION_ADDED", Map.of(
                "accountId", accountId,
                "transactionId", transactionId,
                "amount", amount));
    }

    /**
     * Emits a transaction removed event.
     */
    @Async
    public void emitTransactionRemoved(Long accountId, Long transactionId, double amount) {
        emitEvent("TRANSACTION_REMOVED", Map.of(
                "accountId", accountId,
                "transactionId", transactionId,
                "amount", amount));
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
                    Void.class);

            log.debug("Audit event emitted: {}", eventType);
        } catch (Exception e) {
            // Log but don't fail - audit is non-critical
            log.warn("Failed to emit audit event {}: {}", eventType, e.getMessage());
        }
    }
}