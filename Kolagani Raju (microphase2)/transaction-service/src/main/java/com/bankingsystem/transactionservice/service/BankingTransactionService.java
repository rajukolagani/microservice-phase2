
package com.bankingsystem.transactionservice.service;

// keyword: transaction service
import com.bankingsystem.transactionservice.client.AccountClient;
import com.bankingsystem.transactionservice.client.NotificationClient;
import com.bankingsystem.transactionservice.dto.NotificationRequest;
import com.bankingsystem.transactionservice.dto.TransactionRequest;
import com.bankingsystem.transactionservice.model.Transaction;
import com.bankingsystem.transactionservice.repository.TransactionRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class BankingTransactionService {

    private static final Logger log = LoggerFactory.getLogger(BankingTransactionService.class);

    private final TransactionRepository transactionRepository;
    private final AccountClient accountClient;
    private final NotificationClient notificationClient;

    public BankingTransactionService(TransactionRepository transactionRepository,
                                     AccountClient accountClient,
                                     NotificationClient notificationClient) {
        this.transactionRepository = transactionRepository;
        this.accountClient = accountClient;
        this.notificationClient = notificationClient;
    }

    private String generateTransactionId() {
        String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(java.time.LocalDateTime.now());
        return "TXN-" + timestamp + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    @Transactional
    @CircuitBreaker(name = "transactionService", fallbackMethod = "depositFallback")
    public Transaction deposit(TransactionRequest request) {
        String txnId = generateTransactionId();
        Transaction txn = new Transaction();
        txn.setTransactionId(txnId);
        txn.setType("DEPOSIT");
        txn.setAmount(request.getAmount());
        txn.setTimestamp(Instant.now());
        txn.setSourceAccount(null);
        txn.setDestinationAccount(request.getAccountNumber());
        txn.setStatus("PENDING");

        Map<String, Object> body = new HashMap<>();
        body.put("amount", request.getAmount());
        body.put("operation", "CREDIT");
        log.info("keyword: calling account-service for deposit");
        accountClient.updateBalance(request.getAccountNumber(), body);

        txn.setStatus("SUCCESS");
        txn.setMessage("Deposit successful");
        transactionRepository.save(txn);

        sendNotificationSafe(request.getAccountNumber(), txnId, txn.getMessage(), txn.getStatus());
        return txn;
    }

    @Transactional
    @CircuitBreaker(name = "transactionService", fallbackMethod = "withdrawFallback")
    public Transaction withdraw(TransactionRequest request) {
        String txnId = generateTransactionId();
        Transaction txn = new Transaction();
        txn.setTransactionId(txnId);
        txn.setType("WITHDRAW");
        txn.setAmount(request.getAmount());
        txn.setTimestamp(Instant.now());
        txn.setSourceAccount(request.getAccountNumber());
        txn.setDestinationAccount(null);
        txn.setStatus("PENDING");

        Map<String, Object> body = new HashMap<>();
        body.put("amount", request.getAmount());
        body.put("operation", "DEBIT");
        log.info("keyword: calling account-service for withdraw");
        accountClient.updateBalance(request.getAccountNumber(), body);

        txn.setStatus("SUCCESS");
        txn.setMessage("Withdraw successful");
        transactionRepository.save(txn);

        sendNotificationSafe(request.getAccountNumber(), txnId, txn.getMessage(), txn.getStatus());
        return txn;
    }

    @Transactional
    @CircuitBreaker(name = "transactionService", fallbackMethod = "transferFallback")
    public Transaction transfer(TransactionRequest request) {
        if (request.getDestinationAccount() == null || request.getDestinationAccount().isEmpty()) {
            throw new IllegalArgumentException("Destination account required for transfer");
        }
        String txnId = generateTransactionId();
        Transaction txn = new Transaction();
        txn.setTransactionId(txnId);
        txn.setType("TRANSFER");
        txn.setAmount(request.getAmount());
        txn.setTimestamp(Instant.now());
        txn.setSourceAccount(request.getAccountNumber());
        txn.setDestinationAccount(request.getDestinationAccount());
        txn.setStatus("PENDING");

        Map<String, Object> debitBody = new HashMap<>();
        debitBody.put("amount", request.getAmount());
        debitBody.put("operation", "DEBIT");
        Map<String, Object> creditBody = new HashMap<>();
        creditBody.put("amount", request.getAmount());
        creditBody.put("operation", "CREDIT");

        log.info("keyword: calling account-service for transfer debit");
        accountClient.updateBalance(request.getAccountNumber(), debitBody);
        log.info("keyword: calling account-service for transfer credit");
        accountClient.updateBalance(request.getDestinationAccount(), creditBody);

        txn.setStatus("SUCCESS");
        txn.setMessage("Transfer successful");
        transactionRepository.save(txn);

        sendNotificationSafe(request.getAccountNumber(), txnId, txn.getMessage(), txn.getStatus());
        sendNotificationSafe(request.getDestinationAccount(), txnId, txn.getMessage(), txn.getStatus());
        return txn;
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber) {
        return transactionRepository.findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }

    // Fallbacks
    public Transaction depositFallback(TransactionRequest request, Throwable t) {
        log.error("Deposit failed due to circuit breaker: {}", t.getMessage());
        Transaction txn = new Transaction();
        txn.setTransactionId(generateTransactionId());
        txn.setType("DEPOSIT");
        txn.setAmount(request.getAmount());
        txn.setTimestamp(Instant.now());
        txn.setDestinationAccount(request.getAccountNumber());
        txn.setStatus("FAILED");
        txn.setMessage("Deposit failed: " + t.getMessage());
        return transactionRepository.save(txn);
    }

    public Transaction withdrawFallback(TransactionRequest request, Throwable t) {
        log.error("Withdraw failed due to circuit breaker: {}", t.getMessage());
        Transaction txn = new Transaction();
        txn.setTransactionId(generateTransactionId());
        txn.setType("WITHDRAW");
        txn.setAmount(request.getAmount());
        txn.setTimestamp(Instant.now());
        txn.setSourceAccount(request.getAccountNumber());
        txn.setStatus("FAILED");
        txn.setMessage("Withdraw failed: " + t.getMessage());
        return transactionRepository.save(txn);
    }

    public Transaction transferFallback(TransactionRequest request, Throwable t) {
        log.error("Transfer failed due to circuit breaker: {}", t.getMessage());
        Transaction txn = new Transaction();
        txn.setTransactionId(generateTransactionId());
        txn.setType("TRANSFER");
        txn.setAmount(request.getAmount());
        txn.setTimestamp(Instant.now());
        txn.setSourceAccount(request.getAccountNumber());
        txn.setDestinationAccount(request.getDestinationAccount());
        txn.setStatus("FAILED");
        txn.setMessage("Transfer failed: " + t.getMessage());
        return transactionRepository.save(txn);
    }

    private void sendNotificationSafe(String accountNumber, String txnId, String message, String status) {
        try {
            NotificationRequest notificationRequest = new NotificationRequest();
            notificationRequest.setAccountNumber(accountNumber);
            notificationRequest.setTransactionId(txnId);
            notificationRequest.setMessage(message);
            notificationRequest.setStatus(status);
            log.info("keyword: sending notification via notification-service");
            notificationClient.sendNotification(notificationRequest);
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
        }
    }
}
