# 🧪 Manual Testing Guide - Crypto Trader Application

## ✅ Step 1: Application Started Successfully
The Spring Boot application is now running! You should see the console menu appear.

---

## 📋 Step 2: Testing Crypto Price Fetching

**What to expect:** When the application starts, it automatically fetches crypto prices from CoinGecko API.

### Check Console Output:
Look for messages like:
```
Fetching latest crypto prices...
Successfully updated crypto prices
```

### Database Check:
Open a new terminal/command prompt and run:
```bash
mysql -u root -p
# Enter password: reethu
USE crypto_trader;
SELECT * FROM crypto_master;
```

**Expected Result:** You should see 8 rows with crypto data (BTC, ETH, BNB, ADA, SOL, DOT, LINK, LTC)

---

## 🛒 Step 3: Test Buy Crypto Functionality

### In the Application Console:
1. **Select Option 1** (Buy Crypto)
2. **View Available Cryptos** - You'll see a list like:
   ```
   Available cryptocurrencies:
     BTC (bitcoin) - $45000.00
     ETH (ethereum) - $3000.00
     ...
   ```
3. **Enter Symbol**: `BTC`
4. **Enter Quantity**: `0.01` (or any small amount)

### Expected Console Output:
```
Successfully bought 0.01000000 BTC at $45000.00 each.
Total cost: $450.00
```

### Database Check:
```sql
-- Check portfolio table
SELECT * FROM portfolio;

-- Check transactions table
SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 5;
```

**Expected Result:** 
- 1 row in `portfolio` table with BTC data
- 1 row in `transactions` table with BUY transaction

---

## 📊 Step 4: Test Portfolio Viewing

### In the Application Console:
1. **Select Option 3** (View Portfolio)
2. **View Portfolio Display**

### Expected Console Output:
```
--- PORTFOLIO ---
Symbol     Quantity        Avg Price    Current Price Value         P&L
---------- --------------- ------------ ------------ ------------ ------------
BTC        0.01000000      $45000.00    $45000.00    $450.00      $0.00
--------------------------------------------------------------------------------
Total Portfolio Value: $450.00
Total Unrealized P&L: $0.00
```

### Database Check:
```sql
SELECT 
    symbol,
    quantity,
    avg_buy_price,
    current_value
FROM portfolio;
```

---

## 💰 Step 5: Test Sell Crypto Functionality

### In the Application Console:
1. **Select Option 2** (Sell Crypto)
2. **View Current Holdings** - You'll see your BTC holding
3. **Enter Symbol**: `BTC`
4. **Enter Quantity**: `0.005` (half of what you bought)

### Expected Console Output:
```
Successfully sold 0.00500000 BTC at $45000.00 each.
Total value: $225.00
```

### Database Check:
```sql
-- Check updated portfolio
SELECT * FROM portfolio;

-- Check new transaction
SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 3;
```

**Expected Result:**
- Portfolio quantity reduced to 0.005
- New SELL transaction added

---

## 📜 Step 6: Test Transaction History

### In the Application Console:
1. **Select Option 4** (View Transaction History)

### Expected Console Output:
```
--- TRANSACTION HISTORY ---
ID    Symbol     Type     Quantity        Price        Total        Timestamp
----- ---------- -------- --------------- ------------ ------------ --------------------
2     BTC        SELL     0.00500000     $45000.00    $225.00      2024-01-15 10:30:45
1     BTC        BUY      0.01000000     $45000.00    $450.00      2024-01-15 10:25:30
```

### Database Check:
```sql
SELECT 
    id,
    symbol,
    type,
    quantity,
    price,
    timestamp
FROM transactions 
ORDER BY timestamp DESC;
```

---

## 🔍 Step 7: Comprehensive Database Verification

### Check All Tables:
```sql
-- Crypto prices
SELECT symbol, name, current_price, last_updated 
FROM crypto_master 
ORDER BY symbol;

-- Portfolio holdings
SELECT 
    p.symbol,
    p.quantity,
    p.avg_buy_price,
    cm.current_price,
    (p.quantity * cm.current_price) as current_value
FROM portfolio p
JOIN crypto_master cm ON p.symbol = cm.symbol;

-- All transactions
SELECT 
    symbol,
    type,
    quantity,
    price,
    timestamp
FROM transactions 
ORDER BY timestamp DESC;
```

### Check Portfolio Value Calculation:
```sql
SELECT 
    symbol,
    quantity,
    avg_buy_price,
    current_value,
    (current_value - (quantity * avg_buy_price)) as unrealized_pnl
FROM portfolio;
```

---

## 🚨 Troubleshooting Common Issues

### Issue 1: No Crypto Prices
**Symptoms:** Empty crypto_master table
**Solution:** Check internet connection and API access

### Issue 2: Buy Transaction Fails
**Symptoms:** "Failed to buy crypto" message
**Solution:** Check if crypto symbol exists in crypto_master table

### Issue 3: Sell Transaction Fails
**Symptoms:** "Insufficient quantity" message
**Solution:** Check portfolio table for available quantity

### Issue 4: Database Connection Error
**Symptoms:** Application won't start
**Solution:** Verify MySQL is running and credentials are correct

---

## 📝 Testing Checklist

- [ ] Application starts successfully
- [ ] Crypto prices are fetched and stored
- [ ] Buy crypto works and creates records
- [ ] Portfolio shows correct holdings
- [ ] Sell crypto works and updates records
- [ ] Transaction history shows all operations
- [ ] Database contains correct data
- [ ] Logs are written to files

---

## 🎯 Next Steps After Testing

1. **Try different cryptocurrencies** (ETH, BNB, etc.)
2. **Test edge cases** (selling more than you have)
3. **Check log files** in the `logs/` directory
4. **Experiment with different quantities**
5. **Verify profit/loss calculations**

---

## 📞 Need Help?

If you encounter any issues:
1. Check the console output for error messages
2. Look at the log files in `logs/` directory
3. Verify database connection and data
4. Try restarting the application

Happy testing! 🚀

