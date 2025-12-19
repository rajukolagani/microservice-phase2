
package com.bankingsystem.transactionservice.client;

// keyword: feign client to account-service
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "account-service", path = "/api/accounts")
public interface AccountClient {

    @PutMapping("/{accountNumber}/balance")
    Map<String, Object> updateBalance(@PathVariable("accountNumber") String accountNumber,
                                      @RequestBody Map<String, Object> body);
}
