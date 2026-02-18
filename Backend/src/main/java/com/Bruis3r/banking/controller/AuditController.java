package com.Bruis3r.banking.controller;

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
        if (accountId != null)
            url.append("accountId=").append(accountId).append("&");
        if (from != null)
            url.append("from=").append(from).append("&");
        if (to != null)
            url.append("to=").append(to).append("&");

        try {
            Object events = restTemplate.getForObject(url.toString(), Object.class);
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
    }
}
