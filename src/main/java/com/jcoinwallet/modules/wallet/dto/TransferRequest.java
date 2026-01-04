package com.jcoinwallet.modules.wallet.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {

    @NotNull
    private Long fromWalletId;
    @NotNull
    private Long toWalletId;
    @NotNull
    private BigDecimal amount;

    private String description;
}
