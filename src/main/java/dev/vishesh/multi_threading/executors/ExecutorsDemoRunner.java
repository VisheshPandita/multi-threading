package dev.vishesh.multi_threading.executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Future;

@Component
public class ExecutorsDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(ExecutorsDemoRunner.class);
    private final PaymentProcessingEngine engine;

    public ExecutorsDemoRunner(PaymentProcessingEngine engine) {
        this.engine = engine;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Thread Executors Demo ==========");
        List<Future<PaymentTransaction>> futures = new ArrayList<>();

        // Simulating a burst of 65 payment requests coming into the gateway.
        // Since max pool is 10 and queue is 50, 65 items will trigger the CallerRunsPolicy!
        for (int i = 1; i <= 65; i++) {
            double amount = Math.random() * 60000; // Generate amounts (some will trigger fraud check > 50k)
            String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
            PaymentTransaction tx = new PaymentTransaction(txnId, amount);
            
            // Submitting tasks asynchronously
            futures.add(engine.submitPayment(tx));
        }

        int success = 0, failedFraud = 0;

        // Waiting for all tasks to complete and fetching results
        for (Future<PaymentTransaction> future : futures) {
            try {
                // future.get() blocks until the specific transaction is fully processed
                PaymentTransaction result = future.get();
                if ("SUCCESS".equals(result.getStatus())) {
                    success++;
                } else if ("FAILED_FRAUD".equals(result.getStatus())) {
                    failedFraud++;
                }
            } catch (Exception e) {
                log.error("Error retrieving transaction result", e);
            }
        }

        log.info("========== Thread Executors Demo Completed ==========");
        log.info("Metrics -> Total Successful: {}, Total Failed (Fraud): {}", success, failedFraud);
        log.info("=====================================================");
    }
}
