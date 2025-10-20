package com.crypto.trader.repository;

import com.crypto.trader.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findBySymbolOrderByTimestampDesc(String symbol);
    
    List<Transaction> findAllByOrderByTimestampDesc();
    
    @Query("SELECT t FROM Transaction t WHERE t.symbol = :symbol ORDER BY t.timestamp DESC")
    List<Transaction> findTransactionsBySymbol(String symbol);
}

