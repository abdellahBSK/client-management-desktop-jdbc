-- ============================================================
--  GESTION CLIENT — Database Setup Script
--  Engine  : MySQL 8.0+
--  Charset : utf8mb4 (full Unicode support)
-- ============================================================

-- ── Create and select database ─────────────────────────────
CREATE DATABASE IF NOT EXISTS gestion_client
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_client;

-- ── Drop existing table (for clean re-runs) ────────────────
DROP TABLE IF EXISTS client;

-- ── Client table ───────────────────────────────────────────
CREATE TABLE client (
    id         INT           AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100)  NOT NULL,
    last_name  VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  UNIQUE,
    phone      VARCHAR(30),
    address    TEXT,
    created_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
                             ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ── Indexes ────────────────────────────────────────────────
-- Support fast ORDER BY / search on names
CREATE INDEX idx_client_last_name  ON client (last_name);
CREATE INDEX idx_client_first_name ON client (first_name);

-- Support fast full-text-style LIKE searches on email
-- (email already has a UNIQUE index; this comment is informational)

-- Support time-range queries (e.g., "show clients added this month")
CREATE INDEX idx_client_created_at ON client (created_at);

-- ── Sample data (optional, comment out in production) ──────
INSERT INTO client (first_name, last_name, email, phone, address) VALUES
    ('Alice',   'Martin',   'alice.martin@example.com',   '0661112233', '12 Rue de Paris, Casablanca'),
    ('Bob',     'Dupont',   'bob.dupont@example.com',     '0622334455', '45 Avenue Hassan II, Rabat'),
    ('Nadia',   'El Fassi', 'nadia.elfassi@example.com',  '0633445566', '8 Bd Zerktouni, Marrakech'),
    ('Youssef', 'Benali',   'youssef.benali@example.com', '0644556677', '3 Rue Ibn Sina, Fès');
