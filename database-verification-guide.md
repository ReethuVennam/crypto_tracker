# Database Verification Guide for Crypto Trader Application

## 1. Check Database Connection

### Using MySQL Command Line:
```bash
# Connect to MySQL
mysql -u root -p
# Enter password: reethu

# Select the database
USE crypto_trader;

# Check if tables exist
SHOW TABLES;

# Check table structures
DESCRIBE crypto_master;
DESCRIBE portfolio;
DESCRIBE transactions;
```

### Using MySQL Workbench or any GUI tool:
- Host: localhost
- Port: 3306
- Username: root
- Password: reethu
- Database: crypto_trader

## 2. Check Data After Running Application

### View all crypto prices:
```sql
SELECT * FROM crypto_master ORDER BY symbol;
```

### View portfolio holdings:
```sql
SELECT * FROM portfolio ORDER BY symbol;
```

### View transaction history:
```sql
SELECT * FROM transactions ORDER BY timestamp DESC;
```

### Check specific crypto price:
```sql
SELECT symbol, name, current_price, last_updated 
FROM crypto_master 
WHERE symbol = 'BTC';
```

## 3. Test Queries

### Portfolio value calculation:
```sql
SELECT 
    p.symbol,
    p.quantity,
    p.avg_buy_price,
    cm.current_price,
    (p.quantity * cm.current_price) as current_value,
    (p.quantity * cm.current_price) - (p.quantity * p.avg_buy_price) as unrealized_pnl
FROM portfolio p
JOIN crypto_master cm ON p.symbol = cm.symbol;
```

### Transaction summary by crypto:
```sql
SELECT 
    symbol,
    type,
    COUNT(*) as transaction_count,
    SUM(quantity) as total_quantity,
    AVG(price) as avg_price
FROM transactions 
GROUP BY symbol, type
ORDER BY symbol, type;
```

### Recent transactions:
```sql
SELECT * FROM transactions 
WHERE timestamp >= DATE_SUB(NOW(), INTERVAL 1 DAY)
ORDER BY timestamp DESC;
```

## 4. Troubleshooting Queries

### Check if data is being inserted:
```sql
-- Check crypto_master table
SELECT COUNT(*) as crypto_count FROM crypto_master;

-- Check portfolio table
SELECT COUNT(*) as portfolio_count FROM portfolio;

-- Check transactions table
SELECT COUNT(*) as transaction_count FROM transactions;
```

### Check for any errors in data:
```sql
-- Check for null prices
SELECT * FROM crypto_master WHERE current_price IS NULL;

-- Check for invalid quantities
SELECT * FROM portfolio WHERE quantity <= 0;

-- Check for missing timestamps
SELECT * FROM transactions WHERE timestamp IS NULL;
```

## 5. Manual Data Insertion (for testing)

### Insert sample crypto data:
```sql
INSERT INTO crypto_master (symbol, name, current_price, last_updated) VALUES
('BTC', 'Bitcoin', 45000.00, NOW()),
('ETH', 'Ethereum', 3000.00, NOW())
ON DUPLICATE KEY UPDATE 
    current_price = VALUES(current_price),
    last_updated = VALUES(last_updated);
```

### Insert sample portfolio:
```sql
INSERT INTO portfolio (symbol, quantity, avg_buy_price, current_value) VALUES
('BTC', 0.1, 40000.00, 4500.00),
('ETH', 1.0, 2800.00, 3000.00);
```

### Insert sample transaction:
```sql
INSERT INTO transactions (symbol, type, quantity, price, timestamp) VALUES
('BTC', 'BUY', 0.1, 40000.00, NOW()),
('ETH', 'BUY', 1.0, 2800.00, NOW());
```

## 6. Application Logs Check

After running the application, check the logs directory:
- `logs/crypto-trader.log` - General application logs
- `logs/crypto-trader-error.log` - Error logs only

Look for:
- Database connection messages
- API fetch success/failure messages
- Transaction logging messages
- Any error messages

## 7. Quick Verification Steps

1. **Start the application**: `mvn spring-boot:run`
2. **Check console output** for database connection messages
3. **Use the application** to buy some crypto
4. **Check database** using the queries above
5. **Verify logs** in the logs directory

## 8. Common Issues and Solutions

### Database Connection Issues:
- Verify MySQL is running: `mysqladmin -u root -p status`
- Check if database exists: `SHOW DATABASES;`
- Verify credentials in application.properties

### No Data in Tables:
- Check if application started successfully
- Look for API fetch errors in logs
- Verify internet connection for CoinGecko API

### Transaction Issues:
- Check if portfolio has sufficient quantity before selling
- Verify crypto symbol exists in crypto_master table
- Check for constraint violations in logs

