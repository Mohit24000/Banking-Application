package com.banking.BankingApp.controller;

import com.banking.BankingApp.dto.AccountDTO;
import com.banking.BankingApp.dto.CreateAccountRequest;
import com.banking.BankingApp.dto.DepositRequest;
import com.banking.BankingApp.dto.WithdrawRequest;
import com.banking.BankingApp.model.Account;
import com.banking.BankingApp.model.User;
import com.banking.BankingApp.response.AccountCreateResponse;
import com.banking.BankingApp.response.DepositWithdrawResponse;
import com.banking.BankingApp.service.AccountService;
import com.banking.BankingApp.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AuthService authService;

    @PostMapping("/create")
    public ResponseEntity<AccountCreateResponse> createAccount(
            @RequestBody CreateAccountRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = authService.getUserByEmail(userDetails.getUsername());
        Account account = accountService.createAccount(user, request.getAccountType());

        AccountCreateResponse response = new AccountCreateResponse(
                "Account created successfully",
                account.getAccountNumber(),
                account.getAccountType()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/acc-list")
    public ResponseEntity<List<AccountDTO>> getAccounts(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = authService.getUserByEmail(userDetails.getUsername());
        List<AccountDTO> accounts = accountService.getUserAccounts(user.getId());
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccount(@PathVariable Long id) {
        AccountDTO account = accountService.getAccountDTO(id);
        return ResponseEntity.ok(account);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<DepositWithdrawResponse> deposit(
            @PathVariable Long id,
            @RequestBody DepositRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Account account = accountService.deposit(id, request.getAmount(), userDetails.getUsername());

        DepositWithdrawResponse response = new DepositWithdrawResponse(
                "Deposit successful",
                account.getAccountNumber(),
                account.getBalance()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<?> withdraw(
            @PathVariable Long id,
            @RequestBody WithdrawRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            Account account = accountService.withdraw(id, request.getAmount(), userDetails.getUsername());

            DepositWithdrawResponse response = new DepositWithdrawResponse(
                    "Withdrawal successful",
                    account.getAccountNumber(),
                    account.getBalance()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}