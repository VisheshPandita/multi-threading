package dev.vishesh.multi_threading.completable_future;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Mocks out external IO-bound services (like REST calls or DB queries) 
 * that take time to execute.
 */
@Service
public class ExternalServices {
    private static final Logger log = LoggerFactory.getLogger(ExternalServices.class);

    public boolean performFraudCheck(PaymentRequest request) {
        log.info("Starting Fraud Check for {}...", request.getTransactionId());
        sleep(400); // Simulate network latency
        boolean isSafe = request.getAmount() < 10000; // Mock rule
        log.info("Fraud Check complete for {}: Safe={}", request.getTransactionId(), isSafe);
        return isSafe;
    }

    public boolean checkAccountBalance(PaymentRequest request) {
        log.info("Starting Balance Check for {}...", request.getTransactionId());
        sleep(300); // Simulate DB query
        boolean hasFunds = true; // Assume always has funds for demo, except on huge amounts
        log.info("Balance Check complete for {}: HasFunds={}", request.getTransactionId(), hasFunds);
        return hasFunds;
    }

    public String processWithAcquiringBank(PaymentRequest request) {
        log.info("Calling Acquiring Bank for {}...", request.getTransactionId());
        sleep(500); // Simulate external bank API
        log.info("Acquiring Bank processing complete for {}.", request.getTransactionId());
        return "BANK_REF_" + System.currentTimeMillis();
    }

    public void sendUserNotification(PaymentRequest request, String status) {
        log.info("Sending push notification for {}: Status={}", request.getTransactionId(), status);
        sleep(100);
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
