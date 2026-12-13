// Web service entry point: REST API /items + frontend from /public
const express = require("express");
const path = require("path");
const itemsRouter = require("./items");

const app = express();
const PORT = 3000;

app.use(express.json());                                         // JSON body → req.body
app.use(express.static(path.join(__dirname, "..", "public")));   // frontend files

app.use("/items", itemsRouter);                                  // REST API

// Malformed JSON in the request body → 400
app.use((err, req, res, next) => {
  if (err.type === "entity.parse.failed") return res.status(400).json({ error: "Invalid JSON" });
  console.error(err);
  res.status(500).json({ error: "Internal server error" });
});

app.listen(PORT, () => console.log(`Server running on http://localhost:${PORT}`));