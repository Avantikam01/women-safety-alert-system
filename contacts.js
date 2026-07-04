/* ==========================================================================
   contacts.js — Add / edit / delete emergency contacts (max 5).
   ========================================================================== */

const MAX_CONTACTS = 5;
let contactsCache = [];

document.addEventListener("DOMContentLoaded", () => {
  Session.requireAuth();
  loadContacts();
  document.getElementById("contactForm").addEventListener("submit", saveContact);
});

async function loadContacts() {
  const grid = document.getElementById("contactsGrid");
  grid.innerHTML = `<p class="muted">Loading contacts...</p>`;

  try {
    contactsCache = await apiCall("/contacts");
    renderContacts();
  } catch (err) {
    showToast(err.message, "error");
  }
}

function renderContacts() {
  const grid = document.getElementById("contactsGrid");
  const addBtn = document.getElementById("addContactBtn");

  addBtn.disabled = contactsCache.length >= MAX_CONTACTS;
  addBtn.textContent = contactsCache.length >= MAX_CONTACTS ? "Limit Reached (5/5)" : "+ Add Contact";

  if (!contactsCache.length) {
    grid.innerHTML = `
      <div class="empty-state" style="grid-column: 1/-1;">
        <div class="icon">☎</div>
        No emergency contacts yet. Add up to 5 people who should be alerted in an emergency.
      </div>`;
    return;
  }

  grid.innerHTML = contactsCache.map(c => `
    <div class="contact-card">
      <div class="contact-avatar">${initials(c.name)}</div>
      <div class="contact-info">
        <h4>${escapeHtml(c.name)}</h4>
        <span>${escapeHtml(c.relationship || "Contact")} · ${escapeHtml(c.phone)}</span>
      </div>
      <div class="contact-actions">
        <button class="icon-btn" title="Edit" onclick="editContact(${c.id})">✎</button>
        <button class="icon-btn danger" title="Delete" onclick="deleteContact(${c.id})">🗑</button>
      </div>
    </div>
  `).join("");
}

function openContactModal() {
  if (contactsCache.length >= MAX_CONTACTS) {
    showToast("You can only add up to 5 emergency contacts", "error");
    return;
  }
  document.getElementById("modalTitle").textContent = "Add Emergency Contact";
  document.getElementById("contactForm").reset();
  document.getElementById("contactId").value = "";
  document.getElementById("contactModalOverlay").classList.remove("hidden");
}

function editContact(id) {
  const contact = contactsCache.find(c => c.id === id);
  if (!contact) return;

  document.getElementById("modalTitle").textContent = "Edit Emergency Contact";
  document.getElementById("contactId").value = contact.id;
  document.getElementById("contactName").value = contact.name;
  document.getElementById("contactPhone").value = contact.phone;
  document.getElementById("contactRelationship").value = contact.relationship || "Other";
  document.getElementById("contactModalOverlay").classList.remove("hidden");
}

function closeContactModal() {
  document.getElementById("contactModalOverlay").classList.add("hidden");
}

async function saveContact(e) {
  e.preventDefault();
  const btn = document.getElementById("saveContactBtn");
  const id = document.getElementById("contactId").value;

  const payload = {
    name: document.getElementById("contactName").value.trim(),
    phone: document.getElementById("contactPhone").value.trim(),
    relationship: document.getElementById("contactRelationship").value
  };

  btn.disabled = true;
  btn.textContent = "Saving...";

  try {
    if (id) {
      await apiCall(`/contacts/${id}`, { method: "PUT", body: payload });
      showToast("Contact updated successfully");
    } else {
      await apiCall("/contacts", { method: "POST", body: payload });
      showToast("Contact added successfully");
    }
    closeContactModal();
    await loadContacts();
  } catch (err) {
    showToast(err.message, "error");
  } finally {
    btn.disabled = false;
    btn.textContent = "Save Contact";
  }
}

async function deleteContact(id) {
  if (!confirm("Remove this emergency contact?")) return;

  try {
    await apiCall(`/contacts/${id}`, { method: "DELETE" });
    showToast("Contact removed");
    await loadContacts();
  } catch (err) {
    showToast(err.message, "error");
  }
}

function escapeHtml(str) {
  const div = document.createElement("div");
  div.textContent = str;
  return div.innerHTML;
}
