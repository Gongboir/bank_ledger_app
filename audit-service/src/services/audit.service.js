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