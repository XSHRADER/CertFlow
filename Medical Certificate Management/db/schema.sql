-- Medical Certificate Management System
-- MySQL 8.x schema
-- 3NF-oriented design with explicit foreign key behaviors.

SET NAMES utf8mb4;
SET time_zone = '+00:00';

-- Optional: create/use database if needed locally.
-- CREATE DATABASE IF NOT EXISTS medical_certificate_db
--   CHARACTER SET utf8mb4
--   COLLATE utf8mb4_0900_ai_ci;
-- USE medical_certificate_db;

DROP TABLE IF EXISTS medical_certificate;
DROP TABLE IF EXISTS doctor;
DROP TABLE IF EXISTS patient;
DROP TABLE IF EXISTS hospital;

CREATE TABLE hospital (
    hospital_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    hospital_name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    PRIMARY KEY (hospital_id),
    UNIQUE KEY uk_hospital_name_address (hospital_name, address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE doctor (
    doctor_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL DEFAULT '123',
    specialization VARCHAR(120) NOT NULL,
    hospital_id BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (doctor_id),
    KEY idx_doctor_hospital_id (hospital_id),
    CONSTRAINT fk_doctor_hospital
        FOREIGN KEY (hospital_id)
        REFERENCES hospital (hospital_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE patient (
    patient_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL DEFAULT '123',
    age TINYINT UNSIGNED NOT NULL,
    gender ENUM('Male','Female','Other') NOT NULL,
    created_by_doctor_id BIGINT UNSIGNED NULL,
    PRIMARY KEY (patient_id),
    KEY idx_patient_created_by_doctor (created_by_doctor_id),
    CONSTRAINT fk_patient_created_by_doctor
        FOREIGN KEY (created_by_doctor_id)
        REFERENCES doctor (doctor_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT chk_patient_age CHECK (age BETWEEN 0 AND 120)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE medical_certificate (
    certificate_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    patient_id BIGINT UNSIGNED NOT NULL,
    doctor_id BIGINT UNSIGNED NOT NULL,
    issue_date DATE NOT NULL,
    diagnosis TEXT NOT NULL,
    leave_days SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (certificate_id),
    KEY idx_certificate_patient_id (patient_id),
    KEY idx_certificate_doctor_id (doctor_id),
    KEY idx_certificate_issue_date (issue_date),
    CONSTRAINT chk_leave_days CHECK (leave_days <= 365),
    CONSTRAINT fk_certificate_patient
        FOREIGN KEY (patient_id)
        REFERENCES patient (patient_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_certificate_doctor
        FOREIGN KEY (doctor_id)
        REFERENCES doctor (doctor_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
