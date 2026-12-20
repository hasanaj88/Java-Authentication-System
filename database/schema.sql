-- Run on a new, empty demo database. Do not import real or legacy passwords.
CREATE DATABASE IF NOT EXISTS fr01_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE fr01_demo;
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER','SPONSOR','MAINTAINER') NOT NULL DEFAULT 'USER',
    requested_role ENUM('USER','SPONSOR','MAINTAINER') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
-- Provision a separate application account with SELECT and column-level INSERT
-- on (name,email,password_hash,requested_role) only. The database defaults role to USER.
-- Do not give it UPDATE or DELETE. A trusted administrator reviews requests
-- and assigns approved roles separately using their own restricted credentials.
