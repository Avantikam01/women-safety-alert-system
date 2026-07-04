/* ==========================================================================
   dashboard.js — Loads profile stats, initializes the map, and fetches
   nearby police stations for the dashboard page.
   ========================================================================== */

let map, marker;
let currentCoords = null;

document.addEventListener("DOMContentLoaded", async () => {
  Session.requireAuth();

  document.getElementById("greetingDate").textContent = new Date().toLocaleDateString(undefined, {
    weekday: "long", day: "numeric", month: "long", year: "numeric"
  });

  await loadProfile();
  initMap();
  locateMe();
});

async function loadProfile() {
  try {
    const profile = await apiCall("/user/profile");
    document.getElementById("greetingName").textContent = `Hi, ${profile.fullName.split(" ")[0]} 👋`;
    document.getElementById("statContacts").textContent = profile.emergencyContactCount;
    document.getElementById("statAlerts").textContent = profile.totalAlertsSent;
    document.getElementById("statBlood").textContent = profile.bloodGroup || "-";
    document.getElementById("statSince").textContent = new Date(profile.createdAt).toLocaleDateString(undefined, { month: "short", year: "numeric" });
  } catch (err) {
    showToast(err.message, "error");
  }
}

function initMap() {
  map = L.map("map", { zoomControl: true }).setView([20.5937, 78.9629], 4); // default: India
  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 19,
    attribution: "&copy; OpenStreetMap contributors"
  }).addTo(map);
}

function locateMe() {
  if (!navigator.geolocation) {
    showToast("Geolocation is not supported by this browser", "error");
    return;
  }

  navigator.geolocation.getCurrentPosition(
    (position) => {
      const { latitude, longitude } = position.coords;
      currentCoords = { latitude, longitude };

      if (marker) map.removeLayer(marker);
      map.setView([latitude, longitude], 15);
      marker = L.marker([latitude, longitude]).addTo(map).bindPopup("You are here").openPopup();

      const link = `https://www.google.com/maps?q=${latitude},${longitude}`;
      document.getElementById("mapLinkBox").innerHTML = `<a href="${link}" target="_blank">${link}</a>`;

      loadPoliceStations(latitude, longitude);
    },
    (error) => {
      showToast("Could not fetch location: " + error.message, "error");
    },
    { enableHighAccuracy: true, timeout: 10000 }
  );
}

async function loadPoliceStations(lat, lng) {
  const container = document.getElementById("policeList");
  container.innerHTML = `<p class="muted">Searching nearby stations...</p>`;

  try {
    const stations = await apiCall(`/police-stations?lat=${lat}&lng=${lng}&radius=5000`, { auth: false });

    if (!stations.length) {
      container.innerHTML = `<div class="empty-state" style="grid-column: 1/-1;"><div class="icon">🚓</div>No police stations found within 5km. Try again from a different location.</div>`;
      return;
    }

    container.innerHTML = stations.slice(0, 6).map(s => `
      <div class="card">
        <h3>🚓 ${escapeHtml(s.name)}</h3>
        <p class="muted">${s.distanceKm.toFixed(2)} km away</p>
        <a class="btn btn-secondary btn-sm" style="margin-top:10px;" target="_blank"
           href="https://www.google.com/maps?q=${s.latitude},${s.longitude}">Get Directions</a>
      </div>
    `).join("");
  } catch (err) {
    container.innerHTML = `<p class="muted">Could not load police stations right now.</p>`;
  }
}

function escapeHtml(str) {
  const div = document.createElement("div");
  div.textContent = str;
  return div.innerHTML;
}
