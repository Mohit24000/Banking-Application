package com.banking.BankingApp.service;

import com.banking.BankingApp.dto.AccountDTO;
import com.banking.BankingApp.model.Account;
import com.banking.BankingApp.model.User;
import com.banking.BankingApp.repository.AccountRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AuditService auditService;
    private final EmailService emailService;

    @Transactional
    public Account createAccount(User user, String accountType) {
        Account account = new Account();
        account.setUser(user);
        account.setAccountType(accountType);
        account.setBalance(BigDecimal.ZERO);

        Account savedAccount = accountRepository.save(account);

        auditService.log(user.getEmail(), "CREATE_ACCOUNT", "ACCOUNT",
                savedAccount.getId().toString(),
                accountType + " account created: " + savedAccount.getAccountNumber());

        return savedAccount;
    }

    public List<AccountDTO> getUserAccounts(Long userId) {
        return accountRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AccountDTO getAccountDTO(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return convertToDTO(account);
    }

    @Transactional
    public Account deposit(Long accountId, BigDecimal amount, String username) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        Account updatedAccount = accountRepository.save(account);

        try {
            emailService.sendTransactionAlert(account.getUser().getEmail(),
                    account.getAccountNumber(), "DEPOSIT", amount, updatedAccount.getBalance());
        } catch (MessagingException e) {
            e.printStackTrace();
        }

        auditService.log(username, "DEPOSIT", "ACCOUNT",
                accountId.toString(),
                "Deposited INR " + amount + " to account " + account.getAccountNumber());

        return updatedAccount;
    }

    @Transactional
    public Account withdraw(Long accountId, BigDecimal amount, String username) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        account.setBalance(account.getBalance().subtract(amount));
        Account updatedAccount = accountRepository.save(account);

        try {
            emailService.sendTransactionAlert(account.getUser().getEmail(),
                    account.getAccountNumber(), "WITHDRAWAL", amount, updatedAccount.getBalance());
        } catch (MessagingException e) {
            e.printStackTrace();
        }

        auditService.log(username, "WITHDRAW", "ACCOUNT",
                accountId.toString(),
                "Withdrew INR " + amount + " from account " + account.getAccountNumber());

        return updatedAccount;
    }

    private AccountDTO convertToDTO(Account account) {
        AccountDTO dto = new AccountDTO();
        dto.setId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setAccountType(account.getAccountType());
        dto.setBalance(account.getBalance());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setUserEmail(account.getUser().getEmail());
        return dto;
    }
}