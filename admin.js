/* ==========================================================================
   admin.js — Admin login + registered users / all alerts management.
   ========================================================================== */

document.addEventListener("DOMContentLoaded", () => {
  const user = Session.getUser();
  if (Session.isLoggedIn() && user && user.role === "ADMIN") {
    showAdminDashboard();
  }

  document.getElementById("adminLoginForm").addEventListener("submit", handleAdminLogin);

  let searchTimer;
  document.getElementById("userSearchInput").addEventListener("input", (e) => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => loadUsers(e.target.value.trim()), 350);
  });
});

async function handleAdminLogin(e) {
  e.preventDefault();
  const btn = document.getElementById("adminLoginBtn");
  const username = document.getElementById("adminUsername").value.trim();
  const password = document.getElementById("adminPassword").value;
  const msg = document.getElementById("adminFormMsg");

  btn.disabled = true;
  btn.textContent = "Signing in...";

  try {
    const data = await apiCall("/admin/login", { method: "POST", auth: false, body: { username, password } });
    Session.setToken(data.token);
    Session.setUser({ id: data.userId, fullName: data.fullName, email: data.email, role: data.role });

    msg.className = "form-msg success";
    msg.textContent = "Signed in! Loading admin panel...";
    setTimeout(showAdminDashboard, 400);
  } catch (err) {
    msg.className = "form-msg error";
    msg.textContent = err.message;
  } finally {
    btn.disabled = false;
    btn.textContent = "Sign In";
  }
}

function showAdminDashboard() {
  document.getElementById("adminLoginView").classList.add("hidden");
  document.getElementById("adminDashboardView").classList.remove("hidden");
  loadUsers();
  loadAlerts();
}

function adminLogout() {
  Session.clear();
  window.location.href = "admin.html";
}

function showAdminTab(tab) {
  document.getElementById("usersTab").classList.toggle("hidden", tab !== "users");
  document.getElementById("alertsTab").classList.toggle("hidden", tab !== "alerts");
  document.querySelectorAll(".sidebar a").forEach(a => a.classList.remove("active"));
  event.target.closest("a").classList.add("active");
}

async function loadUsers(search = "") {
  const tbody = document.getElementById("usersBody");
  try {
    const query = search ? `?search=${encodeURIComponent(search)}` : "";
    const users = await apiCall(`/admin/users${query}`);

    if (!users.length) {
      tbody.innerHTML = `<tr><td colspan="7" class="muted">No users found.</td></tr>`;
      return;
    }

    tbody.innerHTML = users.map(u => `
      <tr>
        <td>#${u.id}</td>
        <td>${escapeHtml(u.fullName)}</td>
        <td>${escapeHtml(u.email)}</td>
        <td>${escapeHtml(u.phone)}</td>
        <td>${u.bloodGroup || "-"}</td>
        <td>${formatDateTime(u.createdAt)}</td>
        <td><button class="icon-btn danger" title="Delete user" onclick="deleteUser(${u.id})">🗑</button></td>
      </tr>
    `).join("");
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="7" class="muted">${err.message}</td></tr>`;
  }
}

async function deleteUser(id) {
  if (!confirm("Delete this user and all their data? This cannot be undone.")) return;
  try {
    await apiCall(`/admin/users/${id}`, { method: "DELETE" });
    showToast("User deleted");
    loadUsers(document.getElementById("userSearchInput").value.trim());
  } catch (err) {
    showToast(err.message, "error");
  }
}

async function loadAlerts() {
  const tbody = document.getElementById("alertsBody");
  try {
    const alerts = await apiCall("/admin/alerts");

    if (!alerts.length) {
      tbody.innerHTML = `<tr><td colspan="7" class="muted">No alerts recorded yet.</td></tr>`;
      return;
    }

    tbody.innerHTML = alerts.map(a => {
      const badgeClass = a.status === "ACTIVE" ? "badge-active" : a.status === "RESOLVED" ? "badge-resolved" : "badge-false";
      return `
        <tr>
          <td>#${a.id}</td>
          <td>${escapeHtml(a.userFullName)}</td>
          <td>${formatDateTime(a.triggeredAt)}</td>
          <td>${a.latitude.toFixed(5)}, ${a.longitude.toFixed(5)}</td>
          <td><a href="${a.locationLink}" target="_blank" style="color:var(--accent-blue);">View ↗</a></td>
          <td><span class="badge ${badgeClass}">${a.status}</span></td>
          <td><button class="icon-btn danger" title="Delete alert" onclick="deleteAlert(${a.id})">🗑</button></td>
        </tr>`;
    }).join("");
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="7" class="muted">${err.message}</td></tr>`;
  }
}

async function deleteAlert(id) {
  if (!confirm("Delete this alert record?")) return;
  try {
    await apiCall(`/admin/alerts/${id}`, { method: "DELETE" });
    showToast("Alert deleted");
    loadAlerts();
  } catch (err) {
    showToast(err.message, "error");
  }
}

function escapeHtml(str) {
  const div = document.createElement("div");
  div.textContent = str;
  return div.innerHTML;
}
