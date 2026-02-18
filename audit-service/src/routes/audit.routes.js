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