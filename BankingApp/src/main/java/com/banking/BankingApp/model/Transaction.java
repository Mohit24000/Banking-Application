package com.banking.BankingApp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transactionId;

    @ManyToOne
    @JoinColumn(name = "from_account_id")
    @JsonIgnore
    private Account fromAccount;

    @ManyToOne
    @JoinColumn(name = "to_account_id")
    @JsonIgnore
    private Account toAccount;

    private BigDecimal amount;

    private String type; // DEPOSIT, WITHDRAWAL, TRANSFER

    private String description;

    @CreationTimestamp
    private LocalDateTime timestamp;

    @PrePersist
    public void generateTransactionId() {
        if (transactionId == null) {
            transactionId = "TXN" + System.currentTimeMillis();
        }
    }
}