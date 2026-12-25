-- =====================================================================
--  Blood Bank Management System - MySQL Database Script
--
--  Creates the "bloodbank" database, its five tables, the default
--  administrator account and sample data.
--
--  Default login: admin / admin123
--  Note: running this script again resets all tables.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS bloodbank;
USE bloodbank;

-- Remove existing tables (child tables first)
DROP TABLE IF EXISTS donations;
DROP TABLE IF EXISTS blood_requests;
DROP TABLE IF EXISTS blood_stock;
DROP TABLE IF EXISTS donors;
DROP TABLE IF EXISTS admin;

-- ---------------------------------------------------------------------
-- Table 1: admin (administrator accounts, passwords stored as SHA-256 hashes)
-- ---------------------------------------------------------------------
CREATE TABLE admin (
    admin_id   INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(64)  NOT NULL
);

-- ---------------------------------------------------------------------
-- Table 2: donors
-- ---------------------------------------------------------------------
CREATE TABLE donors (
    donor_id      INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    age           INT          NOT NULL,
    contact       VARCHAR(15)  NOT NULL,
    blood_group   VARCHAR(3)   NOT NULL,
    city          VARCHAR(50)  NOT NULL,
    availability  VARCHAR(15)  NOT NULL DEFAULT 'Available'
);

-- ---------------------------------------------------------------------
-- Table 3: blood_stock (available units per blood group)
-- ---------------------------------------------------------------------
CREATE TABLE blood_stock (
    stock_id         INT AUTO_INCREMENT PRIMARY KEY,
    blood_group      VARCHAR(3) NOT NULL UNIQUE,
    units_available  INT        NOT NULL DEFAULT 0
);

-- ---------------------------------------------------------------------
-- Table 4: blood_requests
-- ---------------------------------------------------------------------
CREATE TABLE blood_requests (
    request_id         INT AUTO_INCREMENT PRIMARY KEY,
    stock_id           INT          NOT NULL,
    patient_name       VARCHAR(100) NOT NULL,
    contact            VARCHAR(15)  NOT NULL,
    units_required     INT          NOT NULL,
    hospital_location  VARCHAR(150) NOT NULL,
    request_date       DATE         NOT NULL,
    status             VARCHAR(10)  NOT NULL DEFAULT 'Pending',
    FOREIGN KEY (stock_id) REFERENCES blood_stock(stock_id)
);

-- ---------------------------------------------------------------------
-- Table 5: donations
-- ---------------------------------------------------------------------
CREATE TABLE donations (
    donation_id    INT AUTO_INCREMENT PRIMARY KEY,
    donor_id       INT  NOT NULL,
    stock_id       INT  NOT NULL,
    units          INT  NOT NULL,
    donation_date  DATE NOT NULL,
    FOREIGN KEY (donor_id) REFERENCES donors(donor_id),
    FOREIGN KEY (stock_id) REFERENCES blood_stock(stock_id)
);

-- =====================================================================
--  Initial data
-- =====================================================================

-- Default administrator (password: admin123)
INSERT INTO admin (username, password) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

-- Blood stock for all eight blood groups
INSERT INTO blood_stock (blood_group, units_available) VALUES
('A+', 12),
('A-', 6),
('B+', 15),
('B-', 3),
('O+', 18),
('O-', 4),
('AB+', 8),
('AB-', 2);

-- Sample donors
INSERT INTO donors (name, age, contact, blood_group, city, availability) VALUES
('Rahim Uddin',      25, '01711234567', 'A+',  'Dhaka',      'Available'),
('Karim Hasan',      30, '01812345678', 'B+',  'Chattogram', 'Available'),
('Nusrat Jahan',     22, '01913456789', 'O+',  'Dhaka',      'Available'),
('Tanvir Ahmed',     28, '01614567890', 'AB+', 'Sylhet',     'Not Available'),
('Farhana Akter',    26, '01515678901', 'O-',  'Rajshahi',   'Available'),
('Imran Hossain',    35, '01716789012', 'A-',  'Khulna',     'Available'),
('Sadia Islam',      24, '01817890123', 'B-',  'Dhaka',      'Available'),
('Mahmudul Hasan',   40, '01918901234', 'AB-', 'Barishal',   'Available'),
('Jannatul Ferdous', 23, '01619012345', 'O+',  'Chattogram', 'Not Available'),
('Misha Rahman', 22, '01619034345', 'O-',  'Rajshahi', 'Available'),
('Arif Rahman',      32, '01520123456', 'A+',  'Sylhet',     'Available');

-- Sample donations
INSERT INTO donations (donor_id, stock_id, units, donation_date) VALUES
(1, 1, 1, '2026-11-10'),
(2, 3, 1, '2026-11-15'),
(3, 5, 1, '2026-11-20');

-- Sample patient requests
INSERT INTO blood_requests (stock_id, patient_name, contact, units_required, hospital_location, request_date, status) VALUES
(1, 'Abdul Karim',  '01722334455', 2, 'Dhaka Medical College Hospital', '2026-11-25', 'Approved'),
(5, 'Rokeya Begum', '01833445566', 1, 'Square Hospital, Dhaka',         '2026-11-28', 'Pending'),
(4, 'Shafiq Islam', '01944556677', 3, 'Chattogram Medical College',     '2026-11-30', 'Pending');
