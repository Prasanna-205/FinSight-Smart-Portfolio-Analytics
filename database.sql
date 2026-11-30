CREATE DATABASE IF NOT EXISTS investment_tracker;

USE investment_tracker;

CREATE TABLE IF NOT EXISTS investments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    stock_symbol VARCHAR(20) NOT NULL,
    quantity INT NOT NULL,
    buy_price DECIMAL(12,2) NOT NULL,
    current_price DECIMAL(12,2) NOT NULL,
    purchase_date DATE NOT NULL
);