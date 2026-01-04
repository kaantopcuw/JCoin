package com.jcoinwallet.modules.wallet.dto;

import com.jcoinwallet.core.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TransactionHistoryDTO {
    private String referenceNumber;
    private BigDecimal amount;
    private TransactionType type;
    private LocalDateTime date;
    private String description;

    private Long fromWalletId;
    private Long toWalletId;


}
