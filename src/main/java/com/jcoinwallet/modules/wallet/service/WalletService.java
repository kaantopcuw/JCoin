package com.jcoinwallet.modules.wallet.service;

import com.jcoinwallet.core.entity.Transaction;
import com.jcoinwallet.core.entity.TransactionType;
import com.jcoinwallet.core.entity.User;
import com.jcoinwallet.core.entity.Wallet;
import com.jcoinwallet.core.repository.UserRepository;
import com.jcoinwallet.modules.wallet.dto.*;
import com.jcoinwallet.modules.wallet.repository.TransactionRepository;
import com.jcoinwallet.modules.wallet.repository.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;


    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        return userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public WalletDTO createWallet(CreateWalletRequest createWalletRequest){
        User user = getCurrentUser();
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setCurrency(createWalletRequest.getCurrency());

        Wallet saved = walletRepository.save(wallet);
        return new WalletDTO(saved.getId(), saved.getCurrency(), saved.getBalance());
    }


    public List<WalletDTO> getMyWallets() {
        User user = getCurrentUser();
        return walletRepository.findByUserId(user.getId()).stream().map(wallet -> new WalletDTO(wallet.getId(), wallet.getCurrency(), wallet.getBalance())).toList();
    }

    @Transactional
    public WalletDTO deposit(DepositRequest depositRequest) {
        User user = getCurrentUser();
        Wallet wallet = walletRepository.findById(depositRequest.getWalletId()).orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (!wallet.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You can't deposit to this wallet");
        }

        wallet.setBalance(wallet.getBalance().add(depositRequest.getAmount()));
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setAmount(depositRequest.getAmount());
        transaction.setReferanceNumber(UUID.randomUUID().toString());
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setFromWallet(null);
        transaction.setToWallet(wallet);
        transaction.setDescription("Deposit");

        transactionRepository.save(transaction);

        return new WalletDTO(wallet.getId(), wallet.getCurrency(), wallet.getBalance());
    }

    @Transactional
    public void transfer(TransferRequest transferRequest) {
        if (transferRequest.getFromWalletId().equals(transferRequest.getToWalletId())) {
            throw new RuntimeException("You can't transfer to the same wallet");
        }

        User user = getCurrentUser();
        Wallet fromWallet;
        Wallet toWallet;

        if (transferRequest.getFromWalletId() < transferRequest.getToWalletId()) {
            fromWallet = walletRepository.findByIdWithLock(transferRequest.getFromWalletId()).orElseThrow(() -> new RuntimeException("Wallet not found"));
            toWallet = walletRepository.findByIdWithLock(transferRequest.getToWalletId()).orElseThrow(() -> new RuntimeException("Wallet not found"));
        } else {
            toWallet = walletRepository.findByIdWithLock(transferRequest.getToWalletId()).orElseThrow(() -> new RuntimeException("Wallet not found"));
            fromWallet = walletRepository.findByIdWithLock(transferRequest.getFromWalletId()).orElseThrow(() -> new RuntimeException("Wallet not found"));
        }

        if (!fromWallet.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You can't transfer from this wallet");
        }
        if (fromWallet.getBalance().compareTo(transferRequest.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        if (fromWallet.getCurrency() != toWallet.getCurrency()) {
            throw new RuntimeException("You can't transfer between different currencies");
        }

        fromWallet.setBalance(fromWallet.getBalance().subtract(transferRequest.getAmount()));
        toWallet.setBalance(toWallet.getBalance().add(transferRequest.getAmount()));
        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);

        Transaction transaction = new Transaction();
        transaction.setAmount(transferRequest.getAmount());
        transaction.setReferanceNumber(UUID.randomUUID().toString());
        transaction.setType(TransactionType.TRANSFER);
        transaction.setFromWallet(fromWallet);
        transaction.setToWallet(toWallet);
        transaction.setDescription(transferRequest.getDescription());

        transactionRepository.save(transaction);
    }

    public List<TransactionHistoryDTO> getTransactionHistory(Long walletId, int page, int size) {
        User currentUser = getCurrentUser();

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Cüzdan bulunamadı"));

        if (!wallet.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Bu cüzdanın hareketlerini görme yetkiniz yok!");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Transaction> transactions = transactionRepository.findByFromWalletIdOrToWalletId(walletId, walletId, pageable);

        return transactions.map(transaction -> new TransactionHistoryDTO(transaction.getReferanceNumber(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCreatedAt(),
                transaction.getDescription(),
                transaction.getFromWallet() != null ? transaction.getFromWallet().getId() : null,
                transaction.getToWallet() != null ? transaction.getToWallet().getId() : null
        )).toList();
    }
}
