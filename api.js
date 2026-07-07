/* ==========================================================================
   api.js — Shared fetch wrapper + auth/session helpers used by every page.
   Change BASE_URL if your backend runs on a different host/port.
   ========================================================================== */

const BASE_URL = "http://localhost:8081/api";

const Session = {
  setToken(token) { localStorage.setItem("wsas_token", token); },
  getToken() { return localStorage.getItem("wsas_token"); },
  setUser(user) { localStorage.setItem("wsas_user", JSON.stringify(user)); },
  getUser() {
    const raw = localStorage.getItem("wsas_user");
    return raw ? JSON.parse(raw) : null;
  },
  clear() {
    localStorage.removeItem("wsas_token");
    localStorage.removeItem("wsas_user");
  },
  isLoggedIn() { return !!this.getToken(); },
  requireAuth(redirectTo = "index.html") {
    if (!this.isLoggedIn()) window.location.href = redirectTo;
  },
  requireAdmin(redirectTo = "admin.html") {
    const user = this.getUser();
    if (!this.isLoggedIn() || !user || user.role !== "ADMIN") {
      window.location.href = redirectTo;
    }
  }
};

/**
 * Generic API call wrapper. Automatically attaches the JWT (if present)
 * and parses JSON responses, throwing a readable Error on failure.
 */
async function apiCall(path, { method = "GET", body = null, auth = true } = {}) {
  const headers = { "Content-Type": "application/json" };
  if (auth && Session.getToken()) {
    headers["Authorization"] = `Bearer ${Session.getToken()}`;
  }

  let response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      method,
      headers,
      body: body ? JSON.stringify(body) : null
    });
  } catch (networkErr) {
    throw new Error("Cannot reach the server. Is the backend running on port 8081?");
  }

  let data = null;
  const text = await response.text();
  if (text) {
    try { data = JSON.parse(text); } catch { data = null; }
  }

  if (!response.ok) {
    if (response.status === 401 && auth) {
      Session.clear();
      window.location.href = "index.html";
    }
    const message =
      (data && data.message) ||
      (data && data.errors && Object.values(data.errors)[0]) ||
      `Request failed (${response.status})`;
    throw new Error(message);
  }

  return data;
}

/* ---------------- Toast helper ---------------- */
function showToast(message, type = "success") {
  const existing = document.querySelector(".toast");
  if (existing) existing.remove();

  const toast = document.createElement("div");
  toast.className = `toast ${type === "error" ? "error" : ""}`;
  toast.textContent = message;
  document.body.appendChild(toast);
  setTimeout(() => toast.remove(), 3500);
}

/* ---------------- Small formatting helpers ---------------- */
function formatDateTime(isoString) {
  if (!isoString) return "-";
  const date = new Date(isoString);
  return date.toLocaleString(undefined, {
    day: "2-digit", month: "short", year: "numeric",
    hour: "2-digit", minute: "2-digit"
  });
}

function initials(name) {
  if (!name) return "?";
  return name.trim().split(/\s+/).slice(0, 2).map(w => w[0].toUpperCase()).join("");
}
/* ---------------- Logout ---------------- */
function logout() {
  Session.clear();
  showToast("Logged out successfully");

  setTimeout(() => {
    window.location.href = "index.html";
  }, 500);
}
