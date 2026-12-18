-- Seed data for Medical Certificate Management System
-- Demo accounts only: every sample doctor and patient password is 123. The app hashes
-- these on its next start (DatabaseInitializer), so no plain-text password stays stored.

SET NAMES utf8mb4;
SET time_zone = '+00:00';

START TRANSACTION;

-- Optional cleanup for reseeding
DELETE FROM medical_certificate;
DELETE FROM doctor;
DELETE FROM patient;
DELETE FROM hospital;

-- Hospitals
INSERT INTO hospital (hospital_id, hospital_name, address) VALUES
(1, 'City General Hospital', '12 Main Road, Hyderabad'),
(2, 'Green Valley Medical Center', '44 Park Street, Bangalore');

-- Doctors (password for all = 123)
INSERT INTO doctor (doctor_id, name, password, specialization, hospital_id) VALUES
(1, 'Dr. Arjun Mehta', '123', 'General Physician', 1),
(2, 'Dr. Nisha Rao', '123', 'Orthopedics', 1),
(3, 'Dr. Karan Iyer', '123', 'Cardiology', 2);

-- Patients
INSERT INTO patient (patient_id, name, password, age, gender, created_by_doctor_id) VALUES
(1, 'Rahul Sharma', '123', 28, 'Male', 1),
(2, 'Sneha Reddy', '123', 34, 'Female', 2),
(3, 'Alex Thomas', '123', 22, 'Other', 3);

-- Medical certificates
INSERT INTO medical_certificate (certificate_id, patient_id, doctor_id, issue_date, diagnosis, leave_days) VALUES
(1, 1, 1, '2026-04-01', 'Viral fever with fatigue', 3),
(2, 2, 2, '2026-04-03', 'Lower back strain', 5),
(3, 3, 3, '2026-04-05', 'Mild chest discomfort under observation', 2);

COMMIT;

-- Login test credentials:
-- Doctor ID: 1, Password: 123
-- Doctor ID: 2, Password: 123
-- Doctor ID: 3, Password: 123
