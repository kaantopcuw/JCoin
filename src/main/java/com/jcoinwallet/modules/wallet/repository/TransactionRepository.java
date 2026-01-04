package com.jcoinwallet.modules.wallet.repository;

import com.jcoinwallet.core.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

}
