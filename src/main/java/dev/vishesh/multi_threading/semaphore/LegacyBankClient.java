package dev.vishesh.multi_threading.semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Simulates a legacy downstream bank system that is very fragile.
 * It strictly only allows a limited number of concurrent connections.
 */
@Service
public class LegacyBankClient {
    private static final Logger log = LoggerFactory.getLogger(LegacyBankClient.class);

    public void submitTransfer(String transactionId) {
        log.info("[Legacy Bank] -> Received transfer request for {}", transactionId);
        try {
            // Simulating a slow mainframe processing time
            Thread.sleep(1500); 
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("[Legacy Bank] -> Completed transfer for {}", transactionId);
    }
}
