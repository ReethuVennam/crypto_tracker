package com.crypto.trader.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_snapshots")
public class PortfolioSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_value", precision = 20, scale = 8)
    private BigDecimal totalValue;

    @Column(name = "total_pnl", precision = 20, scale = 8)
    private BigDecimal totalPnL;

    @Column(name = "total_pnl_percent", precision = 10, scale = 4)
    private BigDecimal totalPnLPercent;

    @Column(name = "snapshot_date")
    private LocalDateTime snapshotDate;

    // Constructors
    public PortfolioSnapshot() {}

    public PortfolioSnapshot(BigDecimal totalValue, BigDecimal totalPnL, BigDecimal totalPnLPercent) {
        this.totalValue = totalValue;
        this.totalPnL = totalPnL;
        this.totalPnLPercent = totalPnLPercent;
        this.snapshotDate = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public BigDecimal getTotalPnL() {
        return totalPnL;
    }

    public void setTotalPnL(BigDecimal totalPnL) {
        this.totalPnL = totalPnL;
    }

    public BigDecimal getTotalPnLPercent() {
        return totalPnLPercent;
    }

    public void setTotalPnLPercent(BigDecimal totalPnLPercent) {
        this.totalPnLPercent = totalPnLPercent;
    }

    public LocalDateTime getSnapshotDate() {
        return snapshotDate;
    }

    public void setSnapshotDate(LocalDateTime snapshotDate) {
        this.snapshotDate = snapshotDate;
    }

    @Override
    public String toString() {
        return "PortfolioSnapshot{" +
                "id=" + id +
                ", totalValue=" + totalValue +
                ", totalPnL=" + totalPnL +
                ", totalPnLPercent=" + totalPnLPercent +
                ", snapshotDate=" + snapshotDate +
                '}';
    }
}