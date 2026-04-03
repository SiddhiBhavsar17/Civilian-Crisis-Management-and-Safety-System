-- =============================================
-- Crisis Management System - Sample Data
-- Run AFTER crisis_management_db.sql (schema)
-- =============================================

USE crisis_management_db;

-- -----------------------------------------------------
-- 1. Users (demo login: john / password123, sarah / password123)
-- -----------------------------------------------------
INSERT INTO Users (username, password_hash, full_name, email, phone, location_lat, location_lng) VALUES
('john', 'password123', 'John Smith', 'john.smith@email.com', '+1-555-0101', 31.5234, 34.4415),
('sarah', 'password123', 'Sarah Johnson', 'sarah.j@email.com', '+1-555-0102', 31.5100, 34.4500),
('mike', 'password123', 'Mike Williams', 'mike.w@email.com', '+1-555-0103', 31.5300, 34.4300),
('emma', 'password123', 'Emma Brown', 'emma.b@email.com', '+1-555-0104', 31.5150, 34.4450),
('david', 'password123', 'David Lee', 'david.lee@email.com', '+1-555-0105', 31.5250, 34.4350);

-- -----------------------------------------------------
-- 2. Emergency Contacts (linked to users above)
-- -----------------------------------------------------
INSERT INTO EmergencyContacts (user_id, contact_name, phone, email, relationship, is_primary) VALUES
(1, 'Jane Smith', '+1-555-0201', 'jane.smith@email.com', 'Spouse', TRUE),
(1, 'Tom Smith', '+1-555-0202', 'tom@email.com', 'Brother', FALSE),
(2, 'Robert Johnson', '+1-555-0203', 'robert.j@email.com', 'Father', TRUE),
(2, 'Lisa Johnson', '+1-555-0204', 'lisa@email.com', 'Sister', FALSE),
(3, 'Anna Williams', '+1-555-0205', 'anna.w@email.com', 'Spouse', TRUE),
(4, 'James Brown', '+1-555-0206', 'james.b@email.com', 'Brother', TRUE),
(5, 'Maria Lee', '+1-555-0207', 'maria.lee@email.com', 'Mother', TRUE);

-- -----------------------------------------------------
-- 3. Crisis Events (active incidents)
-- -----------------------------------------------------
INSERT INTO CrisisEvents (event_type, severity, location_lat, location_lng, location_name, description, affected_radius_km, status, reported_at) VALUES
('AIRSTRIKE', 'CRITICAL', 31.5200, 34.4400, 'Downtown Area', 'Heavy airstrike reported in central district', 2.5, 'ACTIVE', NOW() - INTERVAL 2 HOUR),
('MISSILE_ATTACK', 'HIGH', 31.5150, 34.4550, 'North Sector', 'Missile impact near residential zone', 1.5, 'ACTIVE', NOW() - INTERVAL 4 HOUR),
('EXPLOSION', 'MEDIUM', 31.5350, 34.4250, 'Industrial Quarter', 'Explosion at warehouse facility', 0.8, 'RESOLVED', NOW() - INTERVAL 8 HOUR),
('DISASTER', 'CRITICAL', 31.5050, 34.4600, 'East District', 'Building collapse - search and rescue ongoing', 1.2, 'ACTIVE', NOW() - INTERVAL 1 HOUR),
('CONFLICT', 'HIGH', 31.5280, 34.4380, 'South Neighborhood', 'Ongoing conflict zone - avoid area', 2.0, 'ACTIVE', NOW() - INTERVAL 3 HOUR),
('AIRSTRIKE', 'LOW', 31.5100, 34.4200, 'West Outskirts', 'Minor strike - area secured', 0.5, 'MONITORING', NOW() - INTERVAL 12 HOUR);

-- -----------------------------------------------------
-- 4. Alerts (notifications for users)
-- -----------------------------------------------------
INSERT INTO Alerts (event_id, user_id, alert_type, message, severity, acknowledged) VALUES
(1, 1, 'DANGER_ZONE', 'You are within 2.5 km of an active airstrike zone. Seek shelter immediately.', 'CRITICAL', FALSE),
(1, 2, 'DANGER_ZONE', 'You are within 2.5 km of an active airstrike zone. Seek shelter immediately.', 'CRITICAL', FALSE),
(2, 3, 'EMERGENCY', 'Missile attack reported near your location. Evacuate to nearest shelter.', 'HIGH', FALSE),
(4, NULL, 'GENERAL', 'Building collapse in East District. Emergency services deployed.', 'CRITICAL', FALSE),
(5, 4, 'CRITICAL_ZONE', 'Conflict zone active in your area. Do not leave shelter.', 'HIGH', TRUE),
(6, NULL, 'GENERAL', 'West Outskirts area now under monitoring. Proceed with caution.', 'LOW', FALSE);

-- -----------------------------------------------------
-- 5. Messages (emergency communications)
-- -----------------------------------------------------
INSERT INTO Messages (sender_id, message_type, content, recipient_contact_id, status) VALUES
(1, 'I_AM_SAFE', 'I am safe at home. In the basement.', 1, 'SENT'),
(2, 'CHECK_IN', 'All OK here. At community shelter.', NULL, 'SENT'),
(3, 'NEED_HELP', 'Need medical assistance. Minor injuries.', 5, 'PENDING'),
(4, 'I_AM_SAFE', 'Made it to the shelter. Everyone accounted for.', 6, 'DELIVERED'),
(5, 'SOS', 'Trapped in building. Need urgent rescue.', 7, 'PENDING'),
(1, 'CUSTOM', 'Heading to City Shelter North. Will update when I arrive.', 1, 'SENT');

-- -----------------------------------------------------
-- 6. Hospitals
-- -----------------------------------------------------
INSERT INTO Hospitals (name, location_lat, location_lng, address, contact_phone, emergency_line, beds_available, status) VALUES
('City General Hospital', 31.5180, 34.4480, '100 Main St, Central District', '+1-555-1001', '+1-555-9111', 45, 'OPERATIONAL'),
('North Medical Center', 31.5250, 34.4650, '200 North Ave', '+1-555-1002', '+1-555-9112', 12, 'OVERLOADED'),
('East Emergency Clinic', 31.5080, 34.4580, '50 East Blvd', '+1-555-1003', '+1-555-9113', 8, 'OPERATIONAL'),
('West Field Hospital', 31.5120, 34.4150, '75 West Rd', '+1-555-1004', '+1-555-9114', 25, 'OPERATIONAL'),
('South Trauma Center', 31.4980, 34.4400, '300 South St', '+1-555-1005', '+1-555-9115', 0, 'OVERLOADED');

-- -----------------------------------------------------
-- 7. Shelters
-- -----------------------------------------------------
INSERT INTO Shelters (name, location_lat, location_lng, address, capacity, current_occupancy, contact_phone, contact_email, status) VALUES
('City Shelter North', 31.5220, 34.4620, '150 Shelter Rd, North', 500, 342, '+1-555-2001', 'shelter.north@crisis.gov', 'AVAILABLE'),
('Community Center East', 31.5100, 34.4550, '80 Community Ave', 200, 200, '+1-555-2002', 'shelter.east@crisis.gov', 'FULL'),
('School Shelter West', 31.5080, 34.4180, '25 School St', 350, 189, '+1-555-2003', 'shelter.west@crisis.gov', 'AVAILABLE'),
('Stadium Emergency Shelter', 31.4950, 34.4350, 'Stadium Complex, South', 1000, 756, '+1-555-2004', 'shelter.stadium@crisis.gov', 'AVAILABLE'),
('Church Basement Refuge', 31.5300, 34.4320, '15 Church Lane', 80, 80, '+1-555-2005', NULL, 'FULL'),
('Library Safe Zone', 31.5200, 34.4500, '40 Library Square', 120, 45, '+1-555-2006', 'shelter.lib@crisis.gov', 'AVAILABLE');

-- -----------------------------------------------------
-- 8. Food Supply Centers
-- -----------------------------------------------------
INSERT INTO FoodSupplyCenters (name, location_lat, location_lng, address, contact_phone, supplies_available, operating_hours, status) VALUES
('Central Food Distribution', 31.5180, 34.4450, '90 Distribution Ave', '+1-555-3001', TRUE, '06:00-20:00', 'OPEN'),
('North Community Kitchen', 31.5240, 34.4600, '120 Kitchen Rd', '+1-555-3002', TRUE, '24/7', 'OPEN'),
('East Relief Center', 31.5120, 34.4520, '60 Relief St', '+1-555-3003', FALSE, '08:00-18:00', 'LIMITED'),
('West Supply Depot', 31.5150, 34.4200, '200 Depot Blvd', '+1-555-3004', TRUE, '07:00-21:00', 'OPEN'),
('South Aid Station', 31.5000, 34.4420, '45 Aid Lane', '+1-555-3005', TRUE, '24/7', 'OPEN'),
('Mobile Kitchen Unit A', 31.5220, 34.4380, 'Mobile - check hotline', '+1-555-3006', TRUE, 'Variable', 'OPEN');

-- Done!
