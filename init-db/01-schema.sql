-- ==========================================================
-- Car Rental System - PostgreSQL schema
-- Column names use snake_case to match Hibernate's default
-- naming strategy (SpringPhysicalNamingStrategy), which converts
-- camelCase Java field names to snake_case regardless of any
-- explicit @Column(name=...) casing.
-- ==========================================================

CREATE TABLE customers (
    customer_id      SERIAL PRIMARY KEY,
    full_name        VARCHAR(150) NOT NULL,
    email            VARCHAR(150),
    phone            VARCHAR(30),
    national_id      VARCHAR(50),
    address          VARCHAR(255),
    license_number   VARCHAR(50),
    is_blacklisted   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE vehicles (
    vehicle_id       SERIAL PRIMARY KEY,
    make             VARCHAR(100) NOT NULL,
    model            VARCHAR(100) NOT NULL,
    year             INT NOT NULL,
    license_plate    VARCHAR(30),
    category         VARCHAR(50),
    daily_rate       NUMERIC(10, 2) NOT NULL,
    status           VARCHAR(30) NOT NULL DEFAULT 'Available',
    mileage          INT NOT NULL DEFAULT 0,
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE users (
    user_id          SERIAL PRIMARY KEY,
    full_name        VARCHAR(150) NOT NULL,
    email            VARCHAR(150) NOT NULL,
    password_hash    VARCHAR(255) NOT NULL,
    role             VARCHAR(50) NOT NULL,
    is_active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE rentals (
    rental_id          SERIAL PRIMARY KEY,
    customer_id        INT NOT NULL REFERENCES customers(customer_id),
    vehicle_id         INT NOT NULL REFERENCES vehicles(vehicle_id),
    user_id            INT NOT NULL REFERENCES users(user_id),
    start_date         DATE NOT NULL,
    expected_end_date  DATE NOT NULL,
    actual_end_date    DATE,
    daily_rate         NUMERIC(10, 2) NOT NULL,
    total_days         INT,
    total_amount       NUMERIC(10, 2),
    status             VARCHAR(30) NOT NULL DEFAULT 'Active',
    notes              VARCHAR(500),
    created_at         TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE payments (
    payment_id       SERIAL PRIMARY KEY,
    rental_id        INT NOT NULL REFERENCES rentals(rental_id),
    amount           NUMERIC(10, 2) NOT NULL,
    payment_date     TIMESTAMP NOT NULL DEFAULT NOW(),
    payment_method   VARCHAR(50),
    status           VARCHAR(30) NOT NULL DEFAULT 'Pending',
    notes            VARCHAR(500)
);

-- Helpful indexes for the foreign keys used in joins/lookups
CREATE INDEX idx_rentals_customer ON rentals(customer_id);
CREATE INDEX idx_rentals_vehicle ON rentals(vehicle_id);
CREATE INDEX idx_rentals_user ON rentals(user_id);
CREATE INDEX idx_payments_rental ON payments(rental_id);

-- ==========================================================
-- Seed data
-- ==========================================================

-- Default admin account (email: admin@carrental.com / password: admin123)
INSERT INTO users (full_name, email, password_hash, role, is_active)
VALUES ('System Admin', 'admin@carrental.com', 'admin123', 'Admin', true);

-- A regular staff/user account (email: staff@carrental.com / password: staff123)
INSERT INTO users (full_name, email, password_hash, role, is_active)
VALUES ('Staff Member', 'staff@carrental.com', 'staff123', 'User', true);

-- Sample vehicles so the dashboard isn't empty on first run
INSERT INTO vehicles (make, model, year, license_plate, category, daily_rate, status, mileage)
VALUES
    ('Toyota', 'Corolla', 2023, 'SO-1234-AB', 'Sedan', 35.00, 'Available', 12000),
    ('Toyota', 'Land Cruiser', 2022, 'SO-5678-CD', 'SUV', 90.00, 'Available', 25000),
    ('Hyundai', 'Elantra', 2024, 'SO-9012-EF', 'Sedan', 40.00, 'Available', 4000);

