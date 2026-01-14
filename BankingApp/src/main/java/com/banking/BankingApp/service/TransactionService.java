package com.banking.BankingApp.service;

import com.banking.BankingApp.dto.TransactionDTO;
import com.banking.BankingApp.model.Account;
import com.banking.BankingApp.model.Transaction;
import com.banking.BankingApp.repository.AccountRepository;
import com.banking.BankingApp.repository.TransactionRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AuditService auditService;
    private final EmailService emailService;

    @Transactional
    public Transaction transfer(Long fromAccountId, Long toAccountId,
                                BigDecimal amount, String username) {
        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new RuntimeException("From account not found"));

        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new RuntimeException("To account not found"));

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }


        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);


        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setType("TRANSFER");
        transaction.setDescription("Transfer to " + toAccount.getAccountNumber());

        Transaction savedTransaction = transactionRepository.save(transaction);


        try {
            emailService.sendTransactionAlert(fromAccount.getUser().getEmail(),
                    fromAccount.getAccountNumber(), "TRANSFER_OUT", amount, fromAccount.getBalance());

            emailService.sendTransactionAlert(toAccount.getUser().getEmail(),
                    toAccount.getAccountNumber(), "TRANSFER_IN", amount, toAccount.getBalance());
        } catch (MessagingException e) {
            e.printStackTrace();
        }

        auditService.log(username, "TRANSFER", "TRANSACTION",
                savedTransaction.getId().toString(),
                "Transferred INR " + amount + " from " + fromAccount.getAccountNumber() +
                        " to " + toAccount.getAccountNumber());

        return savedTransaction;
    }

    public List<TransactionDTO> getUserTransactions(Long userId) {
        return transactionRepository.findByFromAccountUserIdOrToAccountUserId(userId, userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TransactionDTO> getAccountTransactions(Long accountId) {
        return transactionRepository.findByFromAccountIdOrToAccountId(accountId, accountId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private TransactionDTO convertToDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setTransactionId(transaction.getTransactionId());
        dto.setAmount(transaction.getAmount());
        dto.setType(transaction.getType());
        dto.setDescription(transaction.getDescription());
        dto.setTimestamp(transaction.getTimestamp());

        if (transaction.getFromAccount() != null) {
            dto.setFromAccountNumber(transaction.getFromAccount().getAccountNumber());
        }

        if (transaction.getToAccount() != null) {
            dto.setToAccountNumber(transaction.getToAccount().getAccountNumber());
        }

        return dto;
    }
}