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
