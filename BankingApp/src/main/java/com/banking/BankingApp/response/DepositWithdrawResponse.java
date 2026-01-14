package com.banking.BankingApp.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepositWithdrawResponse {
    private String message;
    private String accountNumber;
    private BigDecimal newBalance;
}
