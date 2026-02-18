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