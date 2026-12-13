// ───────────────────────────────────────────────────────────────
// Frontend logic: talks to the REST API /items with fetch()
// ───────────────────────────────────────────────────────────────
const API = "/items";
const form = document.getElementById("post-form");
const list = document.getElementById("post-list");
const fields = ["title", "author", "content", "course"];
let posts = []; // last loaded posts, used to fill the form when editing

// Sends a request to the API and returns the JSON answer.
// Throws an error with the server's message when the status is not 2xx.
async function api(method, url, body) {
  const options = { method, headers: {} };
  if (body !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }
  const response = await fetch(url, options);
  if (response.status === 204) return null; // DELETE has no body
  const data = await response.json();
  if (!response.ok) throw new Error(data.error || `Request failed (${response.status})`);
  return data;
}

// Green or red message at the top of the page
function showMessage(text, type = "ok") {
  const box = document.getElementById("message");
  box.textContent = text;
  box.className = `message show ${type}`;
  setTimeout(() => box.classList.remove("show"), 4000);
}

// Escapes user text before putting it into HTML (prevents XSS)
function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;").replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;").replaceAll('"', "&quot;");
}

// Draws the table from an array of posts
function renderPosts(items) {
  posts = items;
  if (items.length === 0) {
    list.innerHTML = `<tr><td colspan="7">No posts found.</td></tr>`;
    return;
  }
  list.innerHTML = items
    .map((p) => `<tr>
        <td>${p.id}</td>
        <td>${escapeHtml(p.title)}</td>
        <td>${escapeHtml(p.author)}</td>
        <td>${escapeHtml(p.course)}</td>
        <td>${escapeHtml(p.content)}</td>
        <td>${new Date(p.created_at).toLocaleString()}</td>
        <td class="actions">
          <button class="small" data-action="edit" data-id="${p.id}">Edit</button>
          <button class="small danger" data-action="delete" data-id="${p.id}">Delete</button>
        </td>
      </tr>`)
    .join("");
}

// GET /items → load and show all posts
async function loadPosts() {
  try {
    renderPosts(await api("GET", API));
  } catch (err) {
    showMessage(err.message, "error");
  }
}

// GET /items/:id → show only one post
async function findPost() {
  const id = document.getElementById("search-id").value.trim();
  if (!id) return showMessage("Enter a post id", "error");
  try {
    const post = await api("GET", `${API}/${id}`);
    renderPosts([post]);
  } catch (err) {
    renderPosts([]);
    showMessage(err.message, "error"); // e.g. 404 "Post not found"
  }
}

// Puts the form back into "Add" mode
function resetForm() {
  form.reset();
  document.getElementById("post-id").value = "";
  document.getElementById("form-title").textContent = "Add new post";
  document.getElementById("submit-btn").textContent = "Add post";
  document.getElementById("cancel-btn").classList.add("hidden");
}

// Form submit: POST when adding, PUT when editing
form.addEventListener("submit", async (event) => {
  event.preventDefault(); // do not reload the page
  const id = document.getElementById("post-id").value;
  const data = {};
  fields.forEach((f) => (data[f] = document.getElementById(f).value.trim()));

  try {
    if (id) {
      await api("PUT", `${API}/${id}`, data);
      showMessage("Post updated");
    } else {
      await api("POST", API, data);
      showMessage("Post added");
    }
    resetForm();
    loadPosts();
  } catch (err) {
    showMessage(err.message, "error");
  }
});

// One listener for all Edit / Delete buttons in the table (event delegation)
list.addEventListener("click", async (event) => {
  const button = event.target.closest("button");
  if (!button) return;
  const id = Number(button.dataset.id);

  if (button.dataset.action === "edit") {
    const post = posts.find((p) => p.id === id);
    document.getElementById("post-id").value = post.id;
    fields.forEach((f) => (document.getElementById(f).value = post[f]));
    document.getElementById("form-title").textContent = `Edit post #${post.id}`;
    document.getElementById("submit-btn").textContent = "Save";
    document.getElementById("cancel-btn").classList.remove("hidden");
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  if (button.dataset.action === "delete") {
    if (!confirm(`Delete post #${id}?`)) return;
    try {
      await api("DELETE", `${API}/${id}`);
      showMessage("Post deleted");
      loadPosts();
    } catch (err) {
      showMessage(err.message, "error");
    }
  }
});

document.getElementById("cancel-btn").addEventListener("click", resetForm);
document.getElementById("search-btn").addEventListener("click", findPost);
document.getElementById("show-all-btn").addEventListener("click", () => {
  document.getElementById("search-id").value = "";
  loadPosts();
});

loadPosts(); // load the table when the page opens