package dev.vishesh.multi_threading.coordination;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Demonstrates CountDownLatch.
 * SDE-2 Concept: Fan-out / Fan-in pattern.
 * A parent thread spawns multiple child threads to do parallel work and MUST WAIT
 * for all of them to finish before proceeding to the next step.
 */
public class HighValueWithdrawalProcessor {
    private static final Logger log = LoggerFactory.getLogger(HighValueWithdrawalProcessor.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    public void processWithdrawal(String transactionId) throws InterruptedException {
        log.info("[Transaction {}] Initiating High-Value Withdrawal process.", transactionId);

        // We have 3 mandatory checks to perform.
        CountDownLatch latch = new CountDownLatch(3);

        executor.submit(new RiskAssessmentTask(latch, "KYC Check", 800));
        executor.submit(new RiskAssessmentTask(latch, "Anti-Money Laundering (AML) Check", 1200));
        executor.submit(new RiskAssessmentTask(latch, "Velocity (Fraud) Check", 500));

        log.info("[Transaction {}] Main thread is now waiting for all risk checks to complete...", transactionId);
        
        // Concept: await() blocks the current thread until the latch count reaches zero.
        // We use the timed version to ensure the thread doesn't hang forever if a worker crashes
        // without calling countDown() (though we handled that in the finally block).
        boolean completedInTime = latch.await(2, TimeUnit.SECONDS);

        if (completedInTime) {
            log.info("[Transaction {}] All risk checks passed! Proceeding with fund transfer.", transactionId);
        } else {
            log.error("[Transaction {}] Risk checks timed out! Aborting withdrawal.", transactionId);
        }
    }
    
    public void shutdown() {
        executor.shutdown();
    }
}
