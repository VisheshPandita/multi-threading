package dev.vishesh.multi_threading.virtual_threads;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Simulates a payment gateway service that performs a blocking I/O operation
 * (e.g., calling an external payment processor, database, or fraud service).
 */
@Service
public class PaymentGatewayService {
    private static final Logger log = LoggerFactory.getLogger(PaymentGatewayService.class);

    /**
     * Processes a payment, simulating a blocking I/O call.
     * This method will 'block' the calling thread for a duration.
     * @param transactionId The ID of the transaction to process.
     * @return A processing result string.
     */
    public String processPayment(String transactionId) {
        log.info("[{}] Processing payment... (blocking I/O)", transactionId);
        try {
            // Simulate a network call or database interaction that takes time
            Thread.sleep(500); 
            log.info("[{}] Payment processed. (I/O complete)", transactionId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[{}] Payment processing interrupted.", transactionId);
            return "INTERRUPTED";
        }
        return "SUCCESS-" + transactionId;
    }
}
