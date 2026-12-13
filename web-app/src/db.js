// Connection pool to PostgreSQL (database lms_forum, table forum_posts)
const { Pool } = require("pg");

const pool = new Pool({
  user: process.env.DB_USER || "postgres",
  password: process.env.DB_PASSWORD || "",
  host: process.env.DB_HOST || "localhost",
  port: Number(process.env.DB_PORT) || 5432,
  database: process.env.DB_NAME || "lms_forum",
});

pool.on("error", (err) => console.error("PostgreSQL pool error:", err.message));

module.exports = pool;