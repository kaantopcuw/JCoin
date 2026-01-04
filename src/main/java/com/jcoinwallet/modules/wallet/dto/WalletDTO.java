package com.jcoinwallet.modules.wallet.dto;

import com.jcoinwallet.core.entity.CurrencyType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class WalletDTO {
    private Long id;
    private CurrencyType currency;
    private BigDecimal balance;
}
