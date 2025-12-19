
package com.bankingsystem.accountservice.dto;

// keyword: status update dto
import javax.validation.constraints.NotBlank;

public class StatusUpdateRequest {

    @NotBlank
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
