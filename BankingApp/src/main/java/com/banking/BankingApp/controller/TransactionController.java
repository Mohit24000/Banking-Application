package com.banking.BankingApp.controller;

import com.banking.BankingApp.dto.TransactionDTO;
import com.banking.BankingApp.dto.TransferRequest;
import com.banking.BankingApp.model.Transaction;
import com.banking.BankingApp.model.User;
import com.banking.BankingApp.response.TransactionResponse;
import com.banking.BankingApp.service.AuthService;
import com.banking.BankingApp.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final AuthService authService;

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(
            @RequestBody TransferRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            Transaction transaction = transactionService.transfer(
                    request.getFromAccountId(),
                    request.getToAccountId(),
                    request.getAmount(),
                    userDetails.getUsername()
            );

            TransactionResponse response = new TransactionResponse(
                    "Transfer successful",
                    transaction.getTransactionId(),
                    transaction.getAmount()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getUserTransactions(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = authService.getUserByEmail(userDetails.getUsername());
        List<TransactionDTO> transactions = transactionService.getUserTransactions(user.getId());
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionDTO>> getAccountTransactions(
            @PathVariable Long accountId) {

        List<TransactionDTO> transactions = transactionService.getAccountTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}