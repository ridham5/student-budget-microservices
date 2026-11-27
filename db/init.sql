-- One MySQL server, one database per microservice (no service reads another service's tables).

CREATE DATABASE IF NOT EXISTS UserManagementDB;
CREATE TABLE IF NOT EXISTS UserManagementDB.users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE DATABASE IF NOT EXISTS Lab4Database;  -- Frontend service's read model of users
CREATE TABLE IF NOT EXISTS Lab4Database.users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE DATABASE IF NOT EXISTS BudgetManagementDB;
CREATE TABLE IF NOT EXISTS BudgetManagementDB.budgets (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    email    VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    amount   DECIMAL(10, 2) NOT NULL
);
CREATE TABLE IF NOT EXISTS BudgetManagementDB.tips (    -- filled from the Report/Tip channel
    id    INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    tip   TEXT NOT NULL
);

CREATE DATABASE IF NOT EXISTS DebtManagementDB;
CREATE TABLE IF NOT EXISTS DebtManagementDB.debt (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(255) NOT NULL,
    debt_name     VARCHAR(100) NOT NULL,
    amount        DECIMAL(10, 2) NOT NULL,
    interest_rate DECIMAL(5, 2) NOT NULL,
    due_date      VARCHAR(20)
);

CREATE DATABASE IF NOT EXISTS ReportTipsManagementDB;
CREATE TABLE IF NOT EXISTS ReportTipsManagementDB.reports (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(255) NOT NULL,
    report_text TEXT,
    tip         TEXT
);
