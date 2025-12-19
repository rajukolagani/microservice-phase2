
package com.bankingsystem.transactionservice.repository;

// keyword: transaction repository
import com.bankingsystem.transactionservice.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {

    List<Transaction> findBySourceAccountOrDestinationAccount(String sourceAccount, String destinationAccount);
}
