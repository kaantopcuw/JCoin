package com.jcoinwallet.modules.wallet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositRequest {

    @NotNull
    private Long walletId;

    @NotNull
    private BigDecimal amount;
}
