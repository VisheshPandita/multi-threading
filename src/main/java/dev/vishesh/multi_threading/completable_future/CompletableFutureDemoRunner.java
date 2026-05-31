package dev.vishesh.multi_threading.completable_future;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Order(4)
public class CompletableFutureDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CompletableFutureDemoRunner.class);
    private final PaymentOrchestrator orchestrator;

    public CompletableFutureDemoRunner(PaymentOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting CompletableFuture Demo ==========");

        // Scenario 1: A legitimate, valid payment
        PaymentRequest validTx = new PaymentRequest("TXN-VALID-123", "USER-A", 150.00);
        
        // Scenario 2: A payment that will fail the fraud check (> $10k)
        PaymentRequest fraudTx = new PaymentRequest("TXN-FRAUD-999", "USER-B", 50000.00);

        log.info("Submitting valid transaction...");
        CompletableFuture<String> validResultFuture = orchestrator.executePaymentFlow(validTx);

        log.info("Submitting fraudulent transaction...");
        CompletableFuture<String> fraudResultFuture = orchestrator.executePaymentFlow(fraudTx);

        // Notice how the logs print this line immediately! The orchestrator did not block.
        log.info("Both transactions submitted asynchronously. Main thread is free to do other things.");

        // Wait for them to finish so we can see the results in the CLI logs before the app closes
        String validRef = validResultFuture.join();
        String fraudRef = fraudResultFuture.join();

        log.info("Final Result from validTx: {}", validRef);
        log.info("Final Result from fraudTx: {}", fraudRef);

        log.info("========== CompletableFuture Demo Completed ==========\n");
    }
}