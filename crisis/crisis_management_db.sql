-- =============================================
-- Crisis Management System - Database Schema
-- Run this in MySQL command line or client
-- =============================================

CREATE DATABASE IF NOT EXISTS crisis_management_db;
USE crisis_management_db;

-- -----------------------------------------------------
-- 1. Users (civilians in the system)
-- -----------------------------------------------------
CREATE TABLE Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(50),
    location_lat DOUBLE,
    location_lng DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------------------------------
-- 2. EmergencyContacts (per user)
-- -----------------------------------------------------
CREATE TABLE EmergencyContacts (
    contact_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    contact_name VARCHAR(200) NOT NULL,
    phone VARCHAR(50),
    email VARCHAR(255),
    relationship VARCHAR(100),
    is_primary BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

-- -----------------------------------------------------
-- 3. CrisisEvents (airstrikes, missiles, disasters)
-- -----------------------------------------------------
CREATE TABLE CrisisEvents (
    event_id INT AUTO_INCREMENT PRIMARY KEY,
    event_type ENUM('AIRSTRIKE', 'MISSILE_ATTACK', 'EXPLOSION', 'DISASTER', 'CONFLICT', 'OTHER') NOT NULL,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL,
    location_lat DOUBLE NOT NULL,
    location_lng DOUBLE NOT NULL,
    location_name VARCHAR(255),
    description TEXT,
    affected_radius_km DOUBLE DEFAULT 0,
    status ENUM('ACTIVE', 'RESOLVED', 'MONITORING') DEFAULT 'ACTIVE',
    reported_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL
);

-- -----------------------------------------------------
-- 4. Alerts (triggered by CEP or manual)
-- -----------------------------------------------------
CREATE TABLE Alerts (
    alert_id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NULL,
    user_id INT NULL,
    alert_type ENUM('EMERGENCY', 'DANGER_ZONE', 'CRITICAL_ZONE', 'SHELTER_FULL', 'GENERAL') NOT NULL,
    message TEXT NOT NULL,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL,
    acknowledged BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES CrisisEvents(event_id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE SET NULL
);

-- -----------------------------------------------------
-- 5. Messages (I am Safe, Need Help, SOS, etc.)
-- -----------------------------------------------------
CREATE TABLE Messages (
    message_id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    message_type ENUM('I_AM_SAFE', 'NEED_HELP', 'SOS', 'CHECK_IN', 'CUSTOM') NOT NULL,
    content TEXT,
    recipient_contact_id INT NULL,
    status ENUM('SENT', 'DELIVERED', 'PENDING') DEFAULT 'SENT',
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (recipient_contact_id) REFERENCES EmergencyContacts(contact_id) ON DELETE SET NULL
);

-- -----------------------------------------------------
-- 6. Hospitals
-- -----------------------------------------------------
CREATE TABLE Hospitals (
    hospital_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    location_lat DOUBLE NOT NULL,
    location_lng DOUBLE NOT NULL,
    address VARCHAR(500),
    contact_phone VARCHAR(50),
    emergency_line VARCHAR(50),
    beds_available INT DEFAULT 0,
    status ENUM('OPERATIONAL', 'OVERLOADED', 'CLOSED') DEFAULT 'OPERATIONAL'
);

-- -----------------------------------------------------
-- 7. Shelters
-- -----------------------------------------------------
CREATE TABLE Shelters (
    shelter_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    location_lat DOUBLE NOT NULL,
    location_lng DOUBLE NOT NULL,
    address VARCHAR(500),
    capacity INT NOT NULL DEFAULT 0,
    current_occupancy INT DEFAULT 0,
    contact_phone VARCHAR(50),
    contact_email VARCHAR(255),
    status ENUM('AVAILABLE', 'FULL', 'CLOSED') DEFAULT 'AVAILABLE',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- -----------------------------------------------------
-- 8. FoodSupplyCenters
-- -----------------------------------------------------
CREATE TABLE FoodSupplyCenters (
    center_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    location_lat DOUBLE NOT NULL,
    location_lng DOUBLE NOT NULL,
    address VARCHAR(500),
    contact_phone VARCHAR(50),
    supplies_available BOOLEAN DEFAULT TRUE,
    operating_hours VARCHAR(255),
    status ENUM('OPEN', 'CLOSED', 'LIMITED') DEFAULT 'OPEN'
);

-- -----------------------------------------------------
-- Optional: Sample data for testing (uncomment if needed)
-- -----------------------------------------------------
-- INSERT INTO Users (username, password_hash, full_name, email, phone) VALUES
-- ('john', 'hashedpass123', 'John Doe', 'john@example.com', '+1234567890');
