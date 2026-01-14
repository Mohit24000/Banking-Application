package com.banking.BankingApp.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionDTO {
    private Long id;
    private String transactionId;
    private BigDecimal amount;
    private String type;
    private String description;
    private LocalDateTime timestamp;
    private String fromAccountNumber;
    private String toAccountNumber;
}