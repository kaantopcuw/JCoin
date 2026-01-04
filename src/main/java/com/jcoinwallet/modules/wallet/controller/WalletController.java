package com.jcoinwallet.modules.wallet.controller;

import com.jcoinwallet.modules.wallet.dto.*;
import com.jcoinwallet.modules.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;


    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ResponseEntity<List<WalletDTO>> getMyWallets() {
        return ResponseEntity.ok(walletService.getMyWallets());
    }

    @PostMapping
    public ResponseEntity<WalletDTO> createWallet(@Valid @RequestBody CreateWalletRequest createWalletRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(walletService.createWallet(createWalletRequest));
    }

    @PostMapping("/deposit")
    public ResponseEntity<WalletDTO> deposit(@Valid @RequestBody DepositRequest depositRequest) {
        return ResponseEntity.ok(walletService.deposit(depositRequest));
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest transferRequest) {
        walletService.transfer(transferRequest);
        return ResponseEntity.ok("Transfer successful");
    }

    @GetMapping("/{walletId}/transactions")
    public ResponseEntity<Page<TransactionHistoryDTO>> getTransactionHistory(@PathVariable Long walletId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(walletService.getTransactionHistory(walletId, page, size));
    }
}
