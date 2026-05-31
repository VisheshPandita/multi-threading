package dev.vishesh.multi_threading.semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Service that acts as a gateway to the LegacyBankClient.
 * Uses a Semaphore to protect the downstream system from being overwhelmed.
 */
@Service
public class ThrottledPaymentService {
    private static final Logger log = LoggerFactory.getLogger(ThrottledPaymentService.class);
    
    private final LegacyBankClient legacyBankClient;
    
    // Concept: Semaphore
    // A Semaphore maintains a set of "permits".
    // We restrict concurrent access to the legacy bank to EXACTLY 3 threads at a time.
    // Unlike a Lock (which allows 1 thread), a Semaphore allows N threads.
    private final Semaphore connectionPool = new Semaphore(3, true); // true = fair (FIFO)

    public ThrottledPaymentService(LegacyBankClient legacyBankClient) {
        this.legacyBankClient = legacyBankClient;
    }

    public void processPaymentSafely(String transactionId) {
        log.info("[Gateway] {} is trying to acquire a connection to the legacy bank...", transactionId);
        
        try {
            // SDE-2 Concept: Never block indefinitely if a downstream service is struggling.
            // tryAcquire allows us to wait for a maximum of 3 seconds. 
            // If we can't get a permit in that time, we fail fast (e.g., return HTTP 429 Too Many Requests).
            boolean acquired = connectionPool.tryAcquire(3, TimeUnit.SECONDS);
            
            if (acquired) {
                try {
                    log.info("[Gateway] Connection ACQUIRED for {}. Permits remaining: {}", transactionId, connectionPool.availablePermits());
                    
                    // Critical section: only 3 threads can be inside this block at any given time
                    legacyBankClient.submitTransfer(transactionId);
                    
                } finally {
                    // MUST ALWAYS release the permit in a finally block!
                    // If an exception is thrown in the client, and we don't release, 
                    // we permanently lose a permit. If we lose 3, the whole system deadlocks.
                    connectionPool.release();
                    log.info("[Gateway] Connection RELEASED for {}. Permits remaining: {}", transactionId, connectionPool.availablePermits());
                }
            } else {
                // Rate limiting kick-in
                log.warn("[Gateway] FATAL: Rate limit exceeded or Legacy Bank unresponsive. {} was REJECTED (Failed Fast).", transactionId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[Gateway] Thread interrupted while waiting for permit.", e);
        }
    }
}
