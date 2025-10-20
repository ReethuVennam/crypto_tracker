# Quick Database Verification Commands

## 🚀 Run these commands in a separate terminal while testing:

### 1. Connect to Database
```bash
mysql -u root -p
# Enter password: reethu
USE crypto_trader;
```

### 2. Check Initial State (Before any transactions)
```sql
-- Check if crypto prices are loaded
SELECT COUNT(*) as crypto_count FROM crypto_master;
SELECT symbol, current_price FROM crypto_master LIMIT 5;

-- Check empty portfolio
SELECT COUNT(*) as portfolio_count FROM portfolio;

-- Check empty transactions
SELECT COUNT(*) as transaction_count FROM transactions;
```

### 3. Check After Buying Crypto
```sql
-- Check portfolio after buy
SELECT * FROM portfolio;

-- Check transaction after buy
SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 1;
```

### 4. Check After Selling Crypto
```sql
-- Check updated portfolio
SELECT * FROM portfolio;

-- Check all transactions
SELECT * FROM transactions ORDER BY timestamp DESC;
```

### 5. Comprehensive Check
```sql
-- Full portfolio with current values
SELECT 
    p.symbol,
    p.quantity,
    p.avg_buy_price,
    cm.current_price,
    (p.quantity * cm.current_price) as current_value,
    (p.quantity * cm.current_price) - (p.quantity * p.avg_buy_price) as unrealized_pnl
FROM portfolio p
JOIN crypto_master cm ON p.symbol = cm.symbol;

-- Transaction summary
SELECT 
    symbol,
    type,
    COUNT(*) as count,
    SUM(quantity) as total_quantity,
    AVG(price) as avg_price
FROM transactions 
GROUP BY symbol, type;
```

### 6. Real-time Monitoring
```sql
-- Watch transactions as they happen
SELECT 
    symbol,
    type,
    quantity,
    price,
    timestamp
FROM transactions 
ORDER BY timestamp DESC 
LIMIT 10;
```

