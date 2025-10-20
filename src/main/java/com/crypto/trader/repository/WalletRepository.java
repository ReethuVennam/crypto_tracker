package com.crypto.trader.repository;

import com.crypto.trader.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // Since we have only one wallet for the demo, we can get the first one
    default Wallet getMainWallet() {
        return findAll().stream().findFirst().orElse(null);
    }
}