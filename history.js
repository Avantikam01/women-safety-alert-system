/* ==========================================================================
   history.js — Fetches and renders the logged-in user's past SOS alerts.
   ========================================================================== */

document.addEventListener("DOMContentLoaded", () => {
  Session.requireAuth();
  loadHistory();
});

async function loadHistory() {
  const tbody = document.getElementById("historyBody");

  try {
    const alerts = await apiCall("/alerts/history");

    if (!alerts.length) {
      tbody.innerHTML = `<tr><td colspan="5"><div class="empty-state"><div class="icon">☰</div>No alerts yet. Stay safe — your SOS history will appear here.</div></td></tr>`;
      return;
    }

    tbody.innerHTML = alerts.map(a => {
      const dt = new Date(a.triggeredAt);
      const badgeClass = a.status === "ACTIVE" ? "badge-active" : a.status === "RESOLVED" ? "badge-resolved" : "badge-false";
      return `
        <tr>
          <td>${dt.toLocaleDateString(undefined, { day: "2-digit", month: "short", year: "numeric" })}</td>
          <td>${dt.toLocaleTimeString(undefined, { hour: "2-digit", minute: "2-digit" })}</td>
          <td>${a.latitude.toFixed(5)}, ${a.longitude.toFixed(5)}</td>
          <td><a href="${a.locationLink}" target="_blank" style="color:var(--accent-blue);">View on Map ↗</a></td>
          <td><span class="badge ${badgeClass}">${a.status}</span></td>
        </tr>`;
    }).join("");
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="5" class="muted">Failed to load history: ${err.message}</td></tr>`;
  }
}
