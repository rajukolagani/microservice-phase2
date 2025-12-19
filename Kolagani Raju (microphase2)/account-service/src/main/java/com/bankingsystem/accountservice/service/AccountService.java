
package com.bankingsystem.accountservice.service;

// keyword: account service
import com.bankingsystem.accountservice.dto.AccountRequest;
import com.bankingsystem.accountservice.dto.BalanceUpdateRequest;
import com.bankingsystem.accountservice.dto.StatusUpdateRequest;
import com.bankingsystem.accountservice.model.Account;
import com.bankingsystem.accountservice.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.Random;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private final AccountRepository accountRepository;
    private final Random random = new Random();

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Account createAccount(AccountRequest request) {
        String accountNumber = generateAccountNumber(request.getHolderName());
        Account account = new Account(
                accountNumber,
                request.getHolderName(),
                request.getInitialBalance(),
                "ACTIVE",
                Instant.now()
        );
        log.info("keyword: creating account {}", accountNumber);
        return accountRepository.save(account);
    }

    public Optional<Account> getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    @Transactional
    public Account updateBalance(String accountNumber, BalanceUpdateRequest request) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new RuntimeException("Account is not ACTIVE");
        }
        double current = account.getBalance() == null ? 0.0 : account.getBalance();
        if ("CREDIT".equalsIgnoreCase(request.getOperation())) {
            current += request.getAmount();
        } else if ("DEBIT".equalsIgnoreCase(request.getOperation())) {
            if (current < request.getAmount()) {
                throw new RuntimeException("Insufficient balance");
            }
            current -= request.getAmount();
        } else {
            throw new RuntimeException("Unknown operation " + request.getOperation());
        }
        account.setBalance(current);
        log.info("keyword: updated balance for {} to {}", accountNumber, current);
        return accountRepository.save(account);
    }

    @Transactional
    public Account updateStatus(String accountNumber, StatusUpdateRequest request) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.setStatus(request.getStatus());
        log.info("keyword: updated status for {} to {}", accountNumber, request.getStatus());
        return accountRepository.save(account);
    }

    @Transactional
    public void deleteAccount(String accountNumber) {
        accountRepository.findByAccountNumber(accountNumber)
                .ifPresent(accountRepository::delete);
    }

    private String generateAccountNumber(String holderName) {
        String initials = holderName.trim().isEmpty() ? "CU" :
                holderName.substring(0, Math.min(2, holderName.length())).toUpperCase();
        String num;
        do {
            int randomNum = 1000 + random.nextInt(9000);
            num = initials + randomNum;
        } while (accountRepository.existsByAccountNumber(num));
        return num;
    }
}
