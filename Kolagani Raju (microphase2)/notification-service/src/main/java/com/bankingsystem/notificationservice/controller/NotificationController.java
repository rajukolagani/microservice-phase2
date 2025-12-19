
package com.bankingsystem.notificationservice.controller;

// keyword: notification rest controller
import com.bankingsystem.notificationservice.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping("/send")
    public ResponseEntity<Void> sendNotification(@RequestBody NotificationRequest request) {
        // Simulate email / log notification
        log.info("keyword: sending notification -> account={}, txn={}, status={}, message={}",
                request.getAccountNumber(), request.getTransactionId(), request.getStatus(), request.getMessage());
        return ResponseEntity.accepted().build();
    }
}
