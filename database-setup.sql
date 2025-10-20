# SQL Script to create database and tables manually (if needed)

-- Create database
CREATE DATABASE IF NOT EXISTS crypto_trader;
USE crypto_trader;

-- Create crypto_master table
CREATE TABLE IF NOT EXISTS crypto_master (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    current_price DECIMAL(20,8),
    last_updated DATETIME,
    INDEX idx_symbol (symbol)
);

-- Create portfolio table
CREATE TABLE IF NOT EXISTS portfolio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    quantity DECIMAL(20,8),
    avg_buy_price DECIMAL(20,8),
    current_value DECIMAL(20,8),
    INDEX idx_symbol (symbol)
);

-- Create transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    type ENUM('BUY', 'SELL') NOT NULL,
    quantity DECIMAL(20,8),
    price DECIMAL(20,8),
    timestamp DATETIME,
    INDEX idx_symbol (symbol),
    INDEX idx_timestamp (timestamp)
);

-- Create price_history table
CREATE TABLE IF NOT EXISTS price_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    price DECIMAL(20,8),
    timestamp DATETIME,
    INDEX idx_symbol_timestamp (symbol, timestamp),
    INDEX idx_symbol (symbol)
);

-- Create price_alerts table
CREATE TABLE IF NOT EXISTS price_alerts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    alert_type VARCHAR(10) NOT NULL,
    target_price DECIMAL(20,8),
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME,
    triggered_at DATETIME,
    INDEX idx_symbol_active (symbol, is_active)
);

-- Create watchlist table
CREATE TABLE IF NOT EXISTS watchlist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    added_at DATETIME,
    INDEX idx_symbol (symbol)
);

-- Create wallet table
CREATE TABLE IF NOT EXISTS wallet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    balance DECIMAL(20,8) DEFAULT 10000.00,
    last_updated DATETIME
);

-- Create portfolio_snapshots table
CREATE TABLE IF NOT EXISTS portfolio_snapshots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    total_value DECIMAL(20,8),
    total_pnl DECIMAL(20,8),
    total_pnl_percent DECIMAL(10,4),
    snapshot_date DATETIME,
    INDEX idx_snapshot_date (snapshot_date)
);

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) DEFAULT 'USER',
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME,
    last_login DATETIME,
    INDEX idx_username (username),
    INDEX idx_email (email)
);

-- Insert some sample data (optional)
INSERT INTO crypto_master (symbol, name, current_price, last_updated) VALUES
('BTC', 'Bitcoin', 45000.00, NOW()),
('ETH', 'Ethereum', 3000.00, NOW()),
('BNB', 'Binance Coin', 300.00, NOW()),
('ADA', 'Cardano', 0.50, NOW()),
('SOL', 'Solana', 100.00, NOW()),
('DOT', 'Polkadot', 20.00, NOW()),
('LINK', 'Chainlink', 15.00, NOW()),
('LTC', 'Litecoin', 150.00, NOW())
ON DUPLICATE KEY UPDATE 
    current_price = VALUES(current_price),
    last_updated = VALUES(last_updated);
