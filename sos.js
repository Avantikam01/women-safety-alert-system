/* ==========================================================================
   sos.js — The core one-tap SOS flow.
   1. Capture live GPS coordinates via the browser Geolocation API
   2. POST them to /api/alerts/sos
   3. Show success confirmation with a shareable Google Maps link
   ========================================================================== */

function triggerSOS() {
  const btn = document.getElementById("sosBtn");
  const status = document.getElementById("sosStatus");

  if (!navigator.geolocation) {
    status.textContent = "Geolocation not supported on this device.";
    showToast("Geolocation is not supported by this browser", "error");
    return;
  }

  btn.disabled = true;
  status.textContent = "Capturing your GPS location...";

  navigator.geolocation.getCurrentPosition(
    async (position) => {
      const { latitude, longitude } = position.coords;
      status.textContent = "Sending emergency alert...";

      try {
        const alert = await apiCall("/alerts/sos", {
          method: "POST",
          body: { latitude, longitude }
        });

        status.textContent = `✅ Alert sent at ${new Date(alert.triggeredAt).toLocaleTimeString()}`;
        showToast("🚨 SOS Alert sent! Your emergency contacts' info & location have been logged.", "success");

        // Refresh dashboard stats + map if available
        if (typeof loadProfile === "function") loadProfile();
        if (typeof locateMe === "function") locateMe();
      } catch (err) {
        status.textContent = "Failed to send alert.";
        showToast(err.message, "error");
      } finally {
        btn.disabled = false;
      }
    },
    (error) => {
      status.textContent = "Could not access location.";
      showToast("Location access denied or unavailable: " + error.message, "error");
      btn.disabled = false;
    },
    { enableHighAccuracy: true, timeout: 10000 }
  );
}
