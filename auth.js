/* ==========================================================================
   auth.js — Login & Registration form handling
   ========================================================================== */

document.addEventListener("DOMContentLoaded", () => {
  // If already logged in as a user, skip straight to dashboard
  const user = Session.getUser();
  if (Session.isLoggedIn() && user && user.role === "USER") {
    if (document.getElementById("loginForm") || document.getElementById("registerForm")) {
      window.location.href = "dashboard.html";
      return;
    }
  }

  const loginForm = document.getElementById("loginForm");
  if (loginForm) loginForm.addEventListener("submit", handleLogin);

  const registerForm = document.getElementById("registerForm");
  if (registerForm) registerForm.addEventListener("submit", handleRegister);
});

function showFormMsg(text, type) {
  const el = document.getElementById("formMsg");
  el.textContent = text;
  el.className = `form-msg ${type}`;
}

async function handleLogin(e) {
  e.preventDefault();
  const btn = document.getElementById("loginBtn");
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;

  btn.disabled = true;
  btn.textContent = "Signing in...";

  try {
    const data = await apiCall("/auth/login", {
      method: "POST",
      auth: false,
      body: { email, password }
    });

    Session.setToken(data.token);
    Session.setUser({ id: data.userId, fullName: data.fullName, email: data.email, role: data.role });

    showFormMsg("Login successful! Redirecting...", "success");
    setTimeout(() => window.location.href = "dashboard.html", 500);
  } catch (err) {
    showFormMsg(err.message, "error");
  } finally {
    btn.disabled = false;
    btn.textContent = "Sign In";
  }
}

async function handleRegister(e) {
  e.preventDefault();
  const btn = document.getElementById("registerBtn");

  const payload = {
    fullName: document.getElementById("fullName").value.trim(),
    email: document.getElementById("email").value.trim(),
    phone: document.getElementById("phone").value.trim(),
    password: document.getElementById("password").value,
    bloodGroup: document.getElementById("bloodGroup").value
  };

  btn.disabled = true;
  btn.textContent = "Creating account...";

  try {
    const data = await apiCall("/auth/register", {
      method: "POST",
      auth: false,
      body: payload
    });

    Session.setToken(data.token);
    Session.setUser({ id: data.userId, fullName: data.fullName, email: data.email, role: data.role });

    showFormMsg("Account created! Redirecting to your dashboard...", "success");
    setTimeout(() => window.location.href = "dashboard.html", 600);
  } catch (err) {
    showFormMsg(err.message, "error");
  } finally {
    btn.disabled = false;
    btn.textContent = "Create Account";
  }
}

function logout() {
  Session.clear();
  window.location.href = "index.html";
}
