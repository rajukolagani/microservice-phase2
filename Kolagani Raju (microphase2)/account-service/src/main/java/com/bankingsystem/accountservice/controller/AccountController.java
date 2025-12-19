
package com.bankingsystem.accountservice.controller;

// keyword: account rest controller
import com.bankingsystem.accountservice.dto.AccountRequest;
import com.bankingsystem.accountservice.dto.BalanceUpdateRequest;
import com.bankingsystem.accountservice.dto.StatusUpdateRequest;
import com.bankingsystem.accountservice.model.Account;
import com.bankingsystem.accountservice.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@Valid @RequestBody AccountRequest request) {
        return ResponseEntity.ok(accountService.createAccount(request));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccount(@PathVariable String accountNumber) {
        return accountService.getAccount(accountNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<Account> updateBalance(@PathVariable String accountNumber,
                                                 @Valid @RequestBody BalanceUpdateRequest request) {
        return ResponseEntity.ok(accountService.updateBalance(accountNumber, request));
    }

    @PutMapping("/{accountNumber}/status")
    public ResponseEntity<Account> updateStatus(@PathVariable String accountNumber,
                                                @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(accountService.updateStatus(accountNumber, request));
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> delete(@PathVariable String accountNumber) {
        accountService.deleteAccount(accountNumber);
        return ResponseEntity.noContent().build();
    }
}
