package com.jcoinwallet.modules.wallet.repository;

import com.jcoinwallet.core.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    public List<Wallet> findByUserId(Long userId);

}
