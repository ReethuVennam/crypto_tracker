package com.crypto.trader.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "portfolio")
public class Portfolio {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "symbol", nullable = false, unique = true)
    private String symbol;
    
    @Column(name = "quantity", precision = 20, scale = 8)
    private BigDecimal quantity;
    
    @Column(name = "avg_buy_price", precision = 20, scale = 8)
    private BigDecimal avgBuyPrice;
    
    @Column(name = "current_value", precision = 20, scale = 8)
    private BigDecimal currentValue;
    
    // Constructors
    public Portfolio() {}
    
    public Portfolio(String symbol, BigDecimal quantity, BigDecimal avgBuyPrice) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.avgBuyPrice = avgBuyPrice;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
    
    public BigDecimal getQuantity() {
        return quantity;
    }
    
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getAvgBuyPrice() {
        return avgBuyPrice;
    }
    
    public void setAvgBuyPrice(BigDecimal avgBuyPrice) {
        this.avgBuyPrice = avgBuyPrice;
    }
    
    public BigDecimal getCurrentValue() {
        return currentValue;
    }
    
    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }
    
    // Helper method to calculate unrealized profit/loss
    public BigDecimal getUnrealizedProfitLoss() {
        if (currentValue != null && avgBuyPrice != null && quantity != null) {
            BigDecimal totalCost = avgBuyPrice.multiply(quantity);
            return currentValue.subtract(totalCost);
        }
        return BigDecimal.ZERO;
    }
    
    @Override
    public String toString() {
        return "Portfolio{" +
                "id=" + id +
                ", symbol='" + symbol + '\'' +
                ", quantity=" + quantity +
                ", avgBuyPrice=" + avgBuyPrice +
                ", currentValue=" + currentValue +
                '}';
    }
}

