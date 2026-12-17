-- Run this only if you are using a locally installed MySQL Server.
-- Hibernate creates/updates the five project tables when Spring Boot starts.
CREATE DATABASE IF NOT EXISTS hospital_admin
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE hospital_admin;

-- After starting the backend, verify the schema with:
-- SHOW TABLES;
-- DESCRIBE departments;
-- DESCRIBE doctors;
-- DESCRIBE patients;
-- DESCRIBE availability_slots;
-- DESCRIBE appointments;
