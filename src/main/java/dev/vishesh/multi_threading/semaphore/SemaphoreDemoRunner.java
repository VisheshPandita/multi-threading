package dev.vishesh.multi_threading.semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Order(8)
public class SemaphoreDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(SemaphoreDemoRunner.class);
    
    private final ThrottledPaymentService throttledPaymentService;

    public SemaphoreDemoRunner(ThrottledPaymentService throttledPaymentService) {
        this.throttledPaymentService = throttledPaymentService;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Semaphore Demo ==========");
        
        // Let's hit the gateway with 10 concurrent requests!
        // Because our Semaphore only has 3 permits:
        // - 3 threads will get in immediately.
        // - The other 7 will wait.
        // - As the first 3 finish (after ~1.5s), the next ones in the FIFO queue will enter.
        // - If some wait longer than 3 seconds (the timeout in tryAcquire), they will be rejected!
        
        ExecutorService executor = Executors.newFixedThreadPool(10);
        
        for (int i = 1; i <= 10; i++) {
            final String txnId = "TXN-" + i;
            executor.submit(() -> throttledPaymentService.processPaymentSafely(txnId));
        }

        executor.shutdown();
        executor.awaitTermination(15, TimeUnit.SECONDS);

        log.info("========== Semaphore Demo Completed ==========\n");
    }
}