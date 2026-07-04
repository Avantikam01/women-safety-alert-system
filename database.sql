-- ============================================================
-- Women Safety & Emergency Alert System - Database Schema
-- ============================================================
-- Run this file once before starting the Spring Boot backend.
-- Note: Spring Boot (spring.jpa.hibernate.ddl-auto=update) will
-- also auto-create/update these tables on first run, but running
-- this script explicitly is recommended for interviews/demos so
-- you can show a clean, well-documented schema.
-- ============================================================

CREATE DATABASE IF NOT EXISTS women_safety_db;
USE women_safety_db;

-- ------------------------------------------------------------
-- Table: users
-- Stores registered app users (the people using the SOS app)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100)  NOT NULL,
    email         VARCHAR(100)  NOT NULL UNIQUE,
    phone         VARCHAR(15)   NOT NULL UNIQUE,
    password      VARCHAR(255)  NOT NULL,           -- BCrypt hashed
    blood_group   VARCHAR(10),
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Table: emergency_contacts
-- Each user can have up to 5 emergency contacts
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS emergency_contacts (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT        NOT NULL,
    name          VARCHAR(100)  NOT NULL,
    phone         VARCHAR(15)   NOT NULL,
    relationship  VARCHAR(50),
    CONSTRAINT fk_contact_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Table: alerts
-- Stores every SOS alert triggered, with GPS coordinates
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS alerts (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT        NOT NULL,
    latitude       DOUBLE        NOT NULL,
    longitude      DOUBLE        NOT NULL,
    location_link  VARCHAR(500),
    triggered_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status         ENUM('ACTIVE','RESOLVED','FALSE_ALARM') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_alert_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Table: admins
-- Admin panel login credentials (separate from regular users)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL              -- BCrypt hashed
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Helpful indexes for common query patterns
-- ------------------------------------------------------------
CREATE INDEX idx_contacts_user_id ON emergency_contacts(user_id);
CREATE INDEX idx_alerts_user_id   ON alerts(user_id);
CREATE INDEX idx_alerts_triggered_at ON alerts(triggered_at);

-- ------------------------------------------------------------
-- Default admin account
-- Username: admin | Password: Admin@123
--
-- NOTE: You do NOT need to insert this manually. The Spring Boot
-- application (WomenSafetyApplication.java -> CommandLineRunner)
-- automatically creates this admin account with a freshly
-- generated BCrypt hash the first time the backend starts, as
-- long as no admin with this username already exists. This is
-- the recommended way to seed the admin account.
-- ------------------------------------------------------------

-- ============================================================
-- End of schema
-- ============================================================
