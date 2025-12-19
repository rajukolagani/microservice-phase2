
package com.bankingsystem.accountservice.dto;

// keyword: balance update dto
import javax.validation.constraints.NotNull;

public class BalanceUpdateRequest {

    @NotNull
    private Double amount;

    @NotNull
    private String operation; // CREDIT or DEBIT

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }
}
