package dev.vishesh.multi_threading.coordination;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Demonstrates CyclicBarrier.
 * SDE-2 Concept: Staged Processing / Phased Workflows.
 * Unlike CountDownLatch (which goes from N to 0 and is done forever), 
 * CyclicBarrier can be REUSED. It's used when threads need to wait for EACH OTHER 
 * to reach a common point before continuing to the next phase of work.
 */
public class EodReconciliationManager {
    private static final Logger log = LoggerFactory.getLogger(EodReconciliationManager.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    public void runEndOfDayReconciliation() throws InterruptedException {
        log.info("=== Starting End-Of-Day (EOD) Regional Reconciliation ===");

        // We have 3 regions: US, EU, and ASIA.
        // The optional Runnable parameter is a "Barrier Action" that executes ONCE 
        // when the last thread reaches the barrier, before releasing the waiting threads.
        CyclicBarrier barrier = new CyclicBarrier(3, () -> {
            log.info(">>>> BARRIER REACHED: All regions completed the current phase. Advancing to next phase... <<<<");
        });

        executor.submit(new LedgerReconciliationWorker(barrier, "REGION-US"));
        executor.submit(new LedgerReconciliationWorker(barrier, "REGION-EU"));
        executor.submit(new LedgerReconciliationWorker(barrier, "REGION-ASIA"));

        // Wait a bit in the main thread for the demonstration to finish
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }
}
