package com.jcoinwallet.modules.wallet.dto;

import com.jcoinwallet.core.entity.CurrencyType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateWalletRequest {

    @NotNull
    private CurrencyType currency;
}
