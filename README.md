# Crypto Trader Console Application

A Spring Boot console application for cryptocurrency trading simulation.

## Features

- **Live Price Fetching**: Fetches real-time cryptocurrency prices from CoinGecko API
- **Buy/Sell Operations**: Simulate buying and selling cryptocurrencies
- **Portfolio Management**: Track holdings with average buy prices and current values
- **Transaction History**: Complete record of all buy/sell transactions
- **Profit/Loss Tracking**: Real-time calculation of unrealized gains/losses
- **Comprehensive Logging**: Log4j2 logging to console and files

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher

## Setup Instructions

### 1. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE crypto_trader;
```

Update the database credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 2. Build and Run

```bash
# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
```

### 3. Usage

The application will start with a console menu:

```
==================================================
           CRYPTO TRADER CONSOLE
==================================================
1. Buy Crypto
2. Sell Crypto
3. View Portfolio
4. View Transaction History
5. Exit
==================================================
```

## Database Schema

The application automatically creates the following tables:

### crypto_master
- `id` (INT, PK, AUTO_INCREMENT)
- `symbol` (VARCHAR) - Crypto symbol (e.g., BTC, ETH)
- `name` (VARCHAR) - Full crypto name
- `current_price` (DECIMAL) - Latest price from API
- `last_updated` (DATETIME) - Last price update time

### portfolio
- `id` (INT, PK, AUTO_INCREMENT)
- `symbol` (VARCHAR) - Crypto symbol
- `quantity` (DECIMAL) - Amount held
- `avg_buy_price` (DECIMAL) - Average purchase price
- `current_value` (DECIMAL) - Current market value

### transactions
- `id` (INT, PK, AUTO_INCREMENT)
- `symbol` (VARCHAR) - Crypto symbol
- `type` (ENUM) - BUY or SELL
- `quantity` (DECIMAL) - Transaction amount
- `price` (DECIMAL) - Transaction price
- `timestamp` (DATETIME) - Transaction time

## Supported Cryptocurrencies

The application fetches prices for:
- Bitcoin (BTC)
- Ethereum (ETH)
- Binance Coin (BNB)
- Cardano (ADA)
- Solana (SOL)
- Polkadot (DOT)
- Chainlink (LINK)
- Litecoin (LTC)

## Logging

Logs are written to:
- Console output
- `logs/crypto-trader.log` - General application logs
- `logs/crypto-trader-error.log` - Error logs only

## API Usage

The application uses the free CoinGecko API:
- Rate limited to 100ms between requests
- No API key required
- Fetches USD prices

## Error Handling

The application includes comprehensive error handling for:
- Invalid user input
- API failures
- Database errors
- Insufficient funds/quantity
- Network connectivity issues

## Architecture

- **Controller**: `ConsoleController` - Handles user interaction
- **Service**: `TradingService` - Business logic for trading operations
- **Service**: `CryptoPriceService` - Price fetching and management
- **Repository**: JPA repositories for data access
- **Entity**: JPA entities for database mapping

## Development

To extend the application:

1. Add new cryptocurrencies in `CryptoPriceService.fetchAndUpdatePrices()`
2. Modify the console menu in `ConsoleController.displayMenu()`
3. Add new trading features in `TradingService`
4. Extend the database schema as needed

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Verify MySQL is running
   - Check credentials in `application.properties`
   - Ensure database exists

2. **API Fetch Errors**
   - Check internet connectivity
   - Verify CoinGecko API is accessible
   - Check rate limiting

3. **Build Errors**
   - Ensure Java 17+ is installed
   - Run `mvn clean install`
   - Check Maven dependencies



