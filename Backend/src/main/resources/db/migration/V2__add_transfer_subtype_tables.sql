-- Flyway Migration V2: Add transfer subtype tables
-- IncomingTransfer and OutgoingTransfer use JOINED inheritance from Transfer
-- No extra columns needed - tables exist only to satisfy the JOINED strategy

CREATE TABLE incoming_transfer (
    id BIGINT PRIMARY KEY,
    CONSTRAINT fk_incoming_transfer FOREIGN KEY (id) REFERENCES transfers(id) ON DELETE CASCADE
);

CREATE TABLE outgoing_transfer (
    id BIGINT PRIMARY KEY,
    CONSTRAINT fk_outgoing_transfer FOREIGN KEY (id) REFERENCES transfers(id) ON DELETE CASCADE
);
