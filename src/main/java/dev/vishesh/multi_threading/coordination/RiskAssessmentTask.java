package dev.vishesh.multi_threading.coordination;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;

/**
 * Represents a single risk check (e.g., KYC, AML, Velocity).
 * Demonstrates the worker side of a CountDownLatch.
 */
public class RiskAssessmentTask implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(RiskAssessmentTask.class);
    
    private final CountDownLatch latch;
    private final String checkName;
    private final long processingTimeMs;

    public RiskAssessmentTask(CountDownLatch latch, String checkName, long processingTimeMs) {
        this.latch = latch;
        this.checkName = checkName;
        this.processingTimeMs = processingTimeMs;
    }

    @Override
    public void run() {
        try {
            log.info("Starting {}...", checkName);
            Thread.sleep(processingTimeMs); // Simulate API call to risk engine
            log.info("{} completed successfully.", checkName);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("{} was interrupted.", checkName);
        } finally {
            // Concept: Always place countDown() in a finally block!
            // If the task throws an exception and fails to count down, 
            // the main thread waiting on the latch will block forever (deadlock).
            latch.countDown();
            log.debug("Latch decremented by {}. Remaining: {}", checkName, latch.getCount());
        }
    }
}
