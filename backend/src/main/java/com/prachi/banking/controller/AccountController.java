package com.prachi.banking.controller;

import com.prachi.banking.dto.CreateAccountRequest;
import com.prachi.banking.dto.TransactionRequest;
import com.prachi.banking.entity.Account;
import com.prachi.banking.entity.Transaction;
import com.prachi.banking.entity.User;
import com.prachi.banking.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @AuthenticationPrincipal User currentUser) {
        Account savedAccount = accountService.createAccount(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAccount);
    }

    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountService.getAllAccounts(currentUser));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccountByNumber(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                accountService.getAccountByNumber(accountNumber, currentUser));
    }

    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                accountService.deposit(accountNumber, request, currentUser));
    }

    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<Account> withdraw(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                accountService.withdraw(accountNumber, request, currentUser));
    }

    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<List<Transaction>> getTransactionHistory(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                accountService.getTransactionHistory(accountNumber, currentUser));
    }
}