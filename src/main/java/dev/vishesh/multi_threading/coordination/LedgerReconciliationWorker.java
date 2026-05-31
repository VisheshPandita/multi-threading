package dev.vishesh.multi_threading.coordination;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

/**
 * Represents a worker processing a regional ledger.
 * Demonstrates the worker side of a CyclicBarrier.
 */
public class LedgerReconciliationWorker implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(LedgerReconciliationWorker.class);

    private final CyclicBarrier barrier;
    private final String region;

    public LedgerReconciliationWorker(CyclicBarrier barrier, String region) {
        this.barrier = barrier;
        this.region = region;
    }

    @Override
    public void run() {
        try {
            // Phase 1: Data Extraction
            log.info("[{}] Phase 1: Extracting transaction data...", region);
            Thread.sleep((long) (Math.random() * 1000) + 500); 
            log.info("[{}] Phase 1 complete. Waiting at barrier...", region);
            barrier.await(); // Waits for all other regions to finish Phase 1

            // Phase 2: Discrepancy Calculation
            log.info("[{}] Phase 2: Calculating discrepancies...", region);
            Thread.sleep((long) (Math.random() * 1000) + 500);
            log.info("[{}] Phase 2 complete. Waiting at barrier...", region);
            barrier.await(); // Waits for all other regions to finish Phase 2

            // Phase 3: Commit to Global Ledger
            log.info("[{}] Phase 3: Committing to Global Ledger...", region);
            Thread.sleep(200);
            log.info("[{}] Phase 3 complete. Waiting at barrier...", region);
            barrier.await(); // Waits for all other regions to finish Phase 3

            log.info("[{}] Workflow completed successfully.", region);

        } catch (InterruptedException | BrokenBarrierException e) {
            log.error("[{}] Worker failed at the barrier.", region, e);
        }
    }
}
