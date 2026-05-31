package dev.vishesh.multi_threading.executors;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;

/**
 * Service that handles the execution of payment tasks.
 * Uses a custom ThreadPoolExecutor to demonstrate SDE-2 level handling of concurrency.
 */
@Service
public class PaymentProcessingEngine {
    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingEngine.class);
    private final ThreadPoolExecutor executorService;

    public PaymentProcessingEngine() {
        /*
         * SDE 2 Concept: Why ThreadPoolExecutor instead of Executors.newFixedThreadPool()?
         * 
         * A typical `Executors.newFixedThreadPool(10)` creates an Unbounded Queue (LinkedBlockingQueue without capacity).
         * If the payment gateway gets a sudden spike (e.g., Black Friday), the queue will grow indefinitely,
         * leading to an OutOfMemoryError (OOM) and crashing the entire application.
         * 
         * By using a custom ThreadPoolExecutor, we can define:
         * 1. Core Pool Size: 5 (Keeps 5 threads alive always).
         * 2. Max Pool Size: 10 (Scales up to 10 threads during spikes).
         * 3. Keep Alive Time: 60s (Idle extra threads die after 60s to save resources).
         * 4. Bounded Queue: ArrayBlockingQueue(50) (Limits the backlog queue to 50 items).
         * 5. ThreadFactory: Custom naming for easier debugging/logging.
         * 6. Rejection Policy: CallerRunsPolicy (If queue is full and threads are maxed, the thread submitting 
         *    the task will run it, applying natural backpressure).
         */
        this.executorService = new ThreadPoolExecutor(
                5,
                10,
                60L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(50),
                new ThreadFactory() {
                    private int count = 1;

                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "payment-worker-" + (count++));
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * Submits a transaction to the engine for processing.
     * @return A Future representing the pending completion of the task.
     */
    public Future<PaymentTransaction> submitPayment(PaymentTransaction transaction) {
        return executorService.submit(new PaymentProcessorTask(transaction));
    }

    /**
     * Ensures the executor is gracefully shut down when the Spring Context closes.
     */
    @PreDestroy
    public void shutdown() {
        log.info("Shutting down Payment Processing Engine...");
        executorService.shutdown();
        try {
            // Wait a while for existing tasks to terminate
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow(); // Cancel currently executing tasks
            }
        } catch (InterruptedException ie) {
            // (Re-)Cancel if current thread also interrupted
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
