# 🚨 SHE-SAFE — Women Safety & Emergency Alert System

A full-stack web application that lets a user trigger a one-tap SOS alert with
live GPS location, manage trusted emergency contacts, view alert history, and
find nearby police stations — with a separate admin console to moderate users
and alerts.

Built as a B.Tech Computer Science resume/placement project using a
production-style stack: **Spring Boot REST APIs + MySQL on the backend**,
**vanilla HTML/CSS/JS on the frontend**, secured with **JWT-based role
authentication** and **BCrypt password hashing**.

---

## 1. Tech Stack

| Layer      | Technology |
|------------|------------|
| Frontend   | HTML5, CSS3, Vanilla JavaScript (responsive, no framework) |
| Backend    | Java 17, Spring Boot 3, Spring Security, Spring Data JPA |
| Database   | MySQL 8 |
| Auth       | JWT (JSON Web Tokens), BCrypt password hashing |
| Maps       | Leaflet.js + OpenStreetMap tiles, Google Maps links |
| Nearby POI | OpenStreetMap Overpass API (no API key required) |
| Build tool | Maven |

---

## 2. Project Structure

```
women-safety-alert-system/
├── backend/                                # Spring Boot (Maven) project
│   ├── pom.xml
│   └── src/main/java/com/womensafety/
│       ├── WomenSafetyApplication.java     # main entry point + admin seeding
│       ├── config/
│       │   └── SecurityConfig.java         # JWT + CORS + role rules
│       ├── security/
│       │   ├── JwtUtil.java                # token generation/validation
│       │   ├── JwtAuthFilter.java          # request interceptor
│       │   └── AuthenticatedPrincipal.java
│       ├── model/                          # JPA entities
│       │   ├── User.java
│       │   ├── EmergencyContact.java
│       │   ├── Alert.java
│       │   └── Admin.java
│       ├── repository/                     # Spring Data JPA repositories
│       │   ├── UserRepository.java
│       │   ├── EmergencyContactRepository.java
│       │   ├── AlertRepository.java
│       │   └── AdminRepository.java
│       ├── dto/                            # request/response payloads
│       ├── service/                        # business logic
│       │   ├── UserService.java
│       │   ├── ContactService.java
│       │   ├── AlertService.java
│       │   ├── AdminService.java
│       │   └── PoliceStationService.java   # Overpass API integration
│       ├── controller/                     # REST controllers
│       │   ├── AuthController.java
│       │   ├── UserController.java
│       │   ├── ContactController.java
│       │   ├── AlertController.java
│       │   ├── PoliceStationController.java
│       │   └── AdminController.java
│       └── exception/                      # global error handling
│   └── src/main/resources/application.properties
│
├── frontend/
│   ├── index.html          # user login
│   ├── register.html       # user registration
│   ├── dashboard.html      # profile, SOS button, live map, nearby police
│   ├── contacts.html       # emergency contacts CRUD
│   ├── history.html        # SOS alert history table
│   ├── admin.html          # admin login + user/alert management console
│   ├── css/style.css       # single shared design system
│   └── js/
│       ├── api.js          # fetch wrapper + session/auth helpers
│       ├── auth.js         # login/register handlers
│       ├── dashboard.js    # profile stats, map, nearby police stations
│       ├── sos.js          # one-tap SOS logic
│       ├── contacts.js     # contacts CRUD
│       ├── history.js      # alert history rendering
│       └── admin.js        # admin console logic
│
├── database.sql            # full MySQL schema + seed notes
└── README.md
```

---

## 3. Database Schema (`database.sql`)

| Table                | Purpose |
|-----------------------|---------|
| `users`               | Registered app users (name, email, phone, hashed password, blood group) |
| `emergency_contacts`  | Up to 5 trusted contacts per user, FK → `users.id` |
| `alerts`               | Every SOS trigger: latitude, longitude, location link, timestamp, status |
| `admins`               | Admin panel login credentials (separate from regular users) |

Run `database.sql` in MySQL Workbench / CLI before starting the backend, **or**
simply start the backend once — Hibernate (`spring.jpa.hibernate.ddl-auto=update`)
will auto-create all tables from the JPA entities, and a default admin account
is seeded automatically on first boot.

---

## 4. REST API Reference

All endpoints are prefixed with `http://localhost:8080/api`. Endpoints marked
🔒 require header `Authorization: Bearer <token>`.

| Method | Endpoint | Description | Auth |
|--------|----------|--------------|------|
| POST | `/auth/register` | Register a new user | Public |
| POST | `/auth/login` | User login → returns JWT | Public |
| GET  | `/user/profile` | Get logged-in user's profile + stats | 🔒 USER |
| GET  | `/contacts` | List my emergency contacts | 🔒 USER |
| POST | `/contacts` | Add a contact (max 5) | 🔒 USER |
| PUT  | `/contacts/{id}` | Edit a contact | 🔒 USER |
| DELETE | `/contacts/{id}` | Delete a contact | 🔒 USER |
| POST | `/alerts/sos` | Trigger SOS with `{latitude, longitude}` | 🔒 USER |
| GET  | `/alerts/history` | My past SOS alerts | 🔒 USER |
| GET  | `/police-stations?lat=&lng=&radius=` | Nearby police stations (OSM Overpass) | Public |
| POST | `/admin/login` | Admin login → returns JWT | Public |
| GET  | `/admin/users?search=` | List / search all users | 🔒 ADMIN |
| DELETE | `/admin/users/{id}` | Delete a user record | 🔒 ADMIN |
| GET  | `/admin/alerts` | List all SOS alerts platform-wide | 🔒 ADMIN |
| DELETE | `/admin/alerts/{id}` | Delete an alert record | 🔒 ADMIN |

---

## 5. Installation & Setup

### Prerequisites
- Java JDK 17+
- Maven 3.8+
- MySQL 8+ (running locally on port 3306)
- A modern browser (Chrome/Edge/Firefox) — needed for Geolocation API
- (Optional) VS Code / IntelliJ IDEA, and the "Live Server" extension for the frontend

### Step 1 — MySQL Setup
```bash
mysql -u root -p
```
```sql
-- Then simply run the provided file:
SOURCE /path/to/women-safety-alert-system/database.sql;
```
Or open `database.sql` in MySQL Workbench and execute it. This creates the
`women_safety_db` database with all 4 tables.

### Step 2 — Configure Database Credentials
Open `backend/src/main/resources/application.properties` and update:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD      # <-- your MySQL password
```

### Step 3 — Run the Backend
```bash
cd backend
mvn spring-boot:run
```
The API starts on **http://localhost:8080**. On first boot you'll see a log line:
```
Default admin created -> username: admin | password: Admin_
```
Use these credentials to log into the Admin Panel.

### Step 4 — Run the Frontend
The frontend is plain HTML/CSS/JS — no build step needed. Serve it with any
static server so the browser Geolocation API works correctly over `http://localhost`:

**Option A — VS Code Live Server**
Right-click `frontend/index.html` → "Open with Live Server".

**Option B — Python**
```bash
cd frontend
python3 -m http.server 5500
```
Then open **http://localhost:5500** in your browser.

> If your frontend runs on a different port, add it to
> `app.cors.allowed-origins` in `application.properties` and restart the backend.

### Step 5 — Try It Out
1. Register a new account at `/register.html`
2. Add up to 5 emergency contacts
3. Click **Locate Me** to allow location access, then hit the big **SOS** button
4. Check **Alert History** to see the logged alert with timestamp & map link
5. Visit `/admin.html` and sign in with `admin` / `Admin@123` to view all users & alerts

---

## 6. Features

- ✅ Secure registration & login with **BCrypt** password hashing
- ✅ **Stateless JWT authentication** with role-based access (`ROLE_USER` / `ROLE_ADMIN`)
- ✅ Personal dashboard: profile summary, live stats, live location map
- ✅ Manage up to **5 emergency contacts** (add / edit / delete)
- ✅ **One-tap SOS button** capturing live GPS via the Browser Geolocation API
- ✅ Every SOS alert stored in MySQL with lat/lng, timestamp, and status
- ✅ Auto-generated **shareable Google Maps link** for every alert
- ✅ Live location shown on an interactive **Leaflet/OpenStreetMap** map
- ✅ **Nearby police stations** fetched from the free OSM Overpass API, sorted by distance
- ✅ Full **alert history** table with date, time, coordinates, and status
- ✅ **Admin console**: view/search all users, view all alerts, delete inappropriate records
- ✅ Fully responsive, mobile-friendly dark UI with a red emergency accent theme
- ✅ Centralized error handling with clean JSON error responses

---

## 7. Screenshots to Capture (for your resume / portfolio / report)

1. **Login page** — show the split hero panel with the SOS tagline
2. **Register page** — filled-in form
3. **Dashboard** — metrics cards + SOS button + live map together
4. **SOS button after trigger** — showing the success toast/status
5. **Nearby police stations** card list with distances
6. **Emergency Contacts page** — with 2–3 contacts added, and the "Add Contact" modal open
7. **Alert History table** — with a few alerts logged
8. **Admin Panel — Users tab** — with the search box used
9. **Admin Panel — Alerts tab** — showing alerts from multiple users
10. **Mobile view** (resize browser to ~375px) of the dashboard, to show responsiveness

---

## 8. Future Scope

- Push/SMS notifications to emergency contacts (Twilio/Firebase Cloud Messaging) when SOS is triggered
- Real-time location tracking during an active alert (WebSocket-based live tracking)
- Fake-call / audio-recording panic feature
- Geofencing: auto-alert when the user enters a marked unsafe zone
- Voice-activated SOS trigger ("Help me" wake word)
- Refresh-token rotation and account email verification
- Dockerize backend + MySQL for one-command deployment
- React/Vue rewrite of the frontend with offline PWA support
- Analytics dashboard for admins (alert heatmap by time/location)

---

## 9. Resume Bullet Points

Use these directly on your resume/portfolio for this project:

> **SHE-SAFE — Women Safety & Emergency Alert System** *(Full-Stack, Java/Spring Boot, MySQL)*
> - Built a responsive frontend with a one-tap SOS module using the browser Geolocation API to capture and transmit live GPS coordinates.
> - Implemented a Java Spring Boot backend exposing 15+ RESTful APIs for authentication, emergency contacts, SOS alerts, and admin moderation.
> - Designed a normalized MySQL schema (users, emergency_contacts, alerts, admins) for user and alert management.
> - Integrated live GPS location with Leaflet/OpenStreetMap and auto-generated shareable Google Maps links per alert.
> - Implemented role-based authentication (`ROLE_USER` / `ROLE_ADMIN`) using stateless JWTs and BCrypt password hashing.
> - Delivered a fully responsive, mobile-friendly UI in HTML, CSS, and JavaScript with an accessible dark emergency-red theme.

---

## 10. Default Credentials (Demo)

| Role  | Username / Email | Password |
|-------|-------------------|----------|
| Admin | `admin@gmail.com`            | `Admin_` |
| User  | *(create via Register page)* | Your registered password |

> ⚠️ Change the default admin password and the `jwt.secret` value in
> `application.properties` before any real deployment.
