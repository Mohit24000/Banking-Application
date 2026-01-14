package com.banking.BankingApp.repository;

import com.banking.BankingApp.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromAccountIdOrToAccountId(Long fromAccountId, Long toAccountId);
    List<Transaction> findByFromAccountUserIdOrToAccountUserId(Long userId, Long userId2);
}