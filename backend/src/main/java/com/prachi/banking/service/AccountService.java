package com.prachi.banking.service;

import com.prachi.banking.ResourceNotFoundException;
import com.prachi.banking.dto.CreateAccountRequest;
import com.prachi.banking.dto.TransactionRequest;
import com.prachi.banking.entity.Account;
import com.prachi.banking.entity.Transaction;
import com.prachi.banking.entity.User;
import com.prachi.banking.repository.AccountRepository;
import com.prachi.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Account createAccount(CreateAccountRequest request, User currentUser) {
        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists");
        }

        Account account = new Account();
        account.setAccountHolderName(request.getAccountHolderName());
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setBalance(BigDecimal.ZERO);
        account.setOwner(currentUser);

        return accountRepository.save(account);
    }

    public List<Account> getAllAccounts(User currentUser) {
        return accountRepository.findAllByOwner_Id(currentUser.getId());
    }

    public Account getAccountByNumber(String accountNumber, User currentUser) {
        return accountRepository
                .findByAccountNumberAndOwner_Id(accountNumber, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    @Transactional
    public Account deposit(String accountNumber, TransactionRequest request,
                           User currentUser) {
        Account account = getAccountByNumber(accountNumber, currentUser);
        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        saveTransaction(accountNumber, "DEPOSIT", amount);

        return account;
    }

    @Transactional
    public Account withdraw(String accountNumber, TransactionRequest request,
                            User currentUser) {
        Account account = getAccountByNumber(accountNumber, currentUser);
        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        saveTransaction(accountNumber, "WITHDRAWAL", amount);

        return account;
    }

    private void saveTransaction(String accountNumber, String type, BigDecimal amount) {
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(accountNumber);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());

        transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionHistory(String accountNumber,
                                                    User currentUser) {
        getAccountByNumber(accountNumber, currentUser);
        return transactionRepository
                .findByAccountNumberOrderByTimestampDesc(accountNumber);
    }
}