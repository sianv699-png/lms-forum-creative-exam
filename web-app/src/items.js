// REST API for discussion forum posts: /items
const express = require("express");
const pool = require("./db");

const router = express.Router();

// Checks a post object. partial = true for PATCH (only sent fields are checked)
function validatePost(body, partial = false) {
  const fields = ["title", "author", "content", "course"];
  for (const field of fields) {
    const value = body[field];
    if (partial && value === undefined) continue;
    if (typeof value !== "string" || value.trim() === "") {
      return `${field} is required`;
    }
  }
  return null;
}

// Turns the :id from the URL into a number, or null if it is not a valid id
const parseId = (value) => (/^\d+$/.test(value) ? Number(value) : null);

// GET /items → all posts
router.get("/", async (req, res) => {
  try {
    const result = await pool.query("SELECT * FROM forum_posts ORDER BY id");
    res.json(result.rows);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Database error" });
  }
});

// GET /items/:id → one post
router.get("/:id", async (req, res) => {
  try {
    const id = parseId(req.params.id);
    if (id === null) return res.status(404).json({ error: "Post not found" });

    const result = await pool.query("SELECT * FROM forum_posts WHERE id = $1", [id]);
    if (result.rows.length === 0) return res.status(404).json({ error: "Post not found" });
    res.json(result.rows[0]);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Database error" });
  }
});

// POST /items → create a post
router.post("/", async (req, res) => {
  try {
    const body = req.body ?? {};
    const error = validatePost(body);
    if (error) return res.status(400).json({ error });

    const { title, author, content, course } = body;
    const result = await pool.query(
      `INSERT INTO forum_posts (title, author, content, course)
       VALUES ($1, $2, $3, $4) RETURNING *`,
      [title.trim(), author.trim(), content.trim(), course.trim()]
    );
    res.status(201).json(result.rows[0]); // 201 Created
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Database error" });
  }
});

// PUT /items/:id → full update (all fields required)
router.put("/:id", async (req, res) => {
  try {
    const id = parseId(req.params.id);
    if (id === null) return res.status(404).json({ error: "Post not found" });

    const body = req.body ?? {};
    const error = validatePost(body);
    if (error) return res.status(400).json({ error });

    const { title, author, content, course } = body;
    const result = await pool.query(
      `UPDATE forum_posts SET title = $1, author = $2, content = $3, course = $4
       WHERE id = $5 RETURNING *`,
      [title.trim(), author.trim(), content.trim(), course.trim(), id]
    );
    if (result.rows.length === 0) return res.status(404).json({ error: "Post not found" });
    res.json(result.rows[0]);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Database error" });
  }
});

// PATCH /items/:id → partial update (only the sent fields change)
router.patch("/:id", async (req, res) => {
  try {
    const id = parseId(req.params.id);
    if (id === null) return res.status(404).json({ error: "Post not found" });

    const body = req.body ?? {};
    const error = validatePost(body, true);
    if (error) return res.status(400).json({ error });

    const { title, author, content, course } = body;
    // COALESCE($1, title): keep the old value when the new one is NULL
    const result = await pool.query(
      `UPDATE forum_posts SET
         title   = COALESCE($1, title),
         author  = COALESCE($2, author),
         content = COALESCE($3, content),
         course  = COALESCE($4, course)
       WHERE id = $5 RETURNING *`,
      [title?.trim() ?? null, author?.trim() ?? null, content?.trim() ?? null, course?.trim() ?? null, id]
    );
    if (result.rows.length === 0) return res.status(404).json({ error: "Post not found" });
    res.json(result.rows[0]);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Database error" });
  }
});

// DELETE /items/:id → delete a post
router.delete("/:id", async (req, res) => {
  try {
    const id = parseId(req.params.id);
    if (id === null) return res.status(404).json({ error: "Post not found" });

    const result = await pool.query("DELETE FROM forum_posts WHERE id = $1 RETURNING id", [id]);
    if (result.rows.length === 0) return res.status(404).json({ error: "Post not found" });
    res.status(204).end(); // 204 No Content
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Database error" });
  }
});

module.exports = router;