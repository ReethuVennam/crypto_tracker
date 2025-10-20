# Quick Live Price Fetch Commands

## 🚀 **Method 1: Use the Application (Recommended)**

Your application now has a **"Refresh Live Prices"** option:

1. **Start the application**: `mvn spring-boot:run`
2. **Choose option 5**: "Refresh Live Prices"
3. **See live prices**: Real-time data from CoinGecko API

## 🔄 **Method 2: Direct Price Fetch**

Run this command to fetch fresh prices:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--fetch-prices"
```

## 📊 **Method 3: Check Current Prices**

```sql
-- Connect to database
mysql -u root -p
# Enter password: reethu
USE crypto_trader;

-- Check current live prices
SELECT symbol, current_price, last_updated 
FROM crypto_master 
ORDER BY current_price DESC;

-- Check when prices were last updated
SELECT 
    symbol,
    current_price,
    TIMESTAMPDIFF(MINUTE, last_updated, NOW()) as minutes_ago
FROM crypto_master 
ORDER BY last_updated DESC;
```

## 🌐 **Method 4: Direct API Call (For Testing)**

You can also test the CoinGecko API directly:

```bash
# Test Bitcoin price
curl "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"

# Test multiple cryptos
curl "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,binancecoin&vs_currencies=usd"
```

## ⚡ **Real-Time Features:**

### **What You Get:**
- ✅ **Live Market Prices** from CoinGecko API
- ✅ **Real-Time Updates** when you refresh
- ✅ **Current Portfolio Values** based on live prices
- ✅ **Accurate P&L Calculations** with live data

### **Price Update Frequency:**
- **On Application Start**: Automatically fetches fresh prices
- **Manual Refresh**: Option 5 in the menu
- **During Trading**: Uses current live prices for buy/sell

### **Expected Live Prices (as of now):**
- **Bitcoin**: ~$112,000+ (varies by minute)
- **Ethereum**: ~$4,100+ (varies by minute)
- **Binance Coin**: ~$1,200+ (varies by minute)
- **Cardano**: ~$0.69+ (varies by minute)
- **Solana**: ~$200+ (varies by minute)

## 🎯 **How to Use:**

1. **Start Application**: `mvn spring-boot:run`
2. **Choose Option 5**: "Refresh Live Prices"
3. **See Live Data**: Real-time prices with timestamps
4. **Trade with Live Prices**: Buy/sell at current market rates

Your crypto trader now fetches **real-time live data**! 🚀

