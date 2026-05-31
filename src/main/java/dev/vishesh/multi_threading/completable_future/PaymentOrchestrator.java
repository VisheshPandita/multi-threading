package dev.vishesh.multi_threading.completable_future;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SDE-2 Level CompletableFuture Orchestration.
 */
@Service
public class PaymentOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(PaymentOrchestrator.class);
    private final ExternalServices externalServices;
    
    // Concept: Custom Executor.
    // By default, CompletableFuture.supplyAsync uses the ForkJoinPool.commonPool().
    // If you do blocking IO (like HTTP calls to a bank) in the common pool, you can starve 
    // the entire JVM of threads. An SDE-2 always provides a custom executor for IO-bound CFs.
    private final ExecutorService ioExecutor = Executors.newFixedThreadPool(10);

    public PaymentOrchestrator(ExternalServices externalServices) {
        this.externalServices = externalServices;
    }

    /**
     * Orchestrates the payment flow asynchronously.
     * Flow:
     * 1. Run Fraud Check & Balance Check IN PARALLEL.
     * 2. Combine their results. If both pass, proceed. If either fails, throw an exception.
     * 3. Call the Acquiring Bank.
     * 4. Send a notification based on success or failure.
     * 
     * Notice how this method returns IMMEDIATELY. It returns a "Future" promise, 
     * without blocking the calling thread.
     */
    public CompletableFuture<String> executePaymentFlow(PaymentRequest request) {
        log.info("--- Orchestrator received {} ---", request.getTransactionId());

        // 1. Kick off parallel async tasks
        CompletableFuture<Boolean> fraudCheckFuture = CompletableFuture.supplyAsync(
                () -> externalServices.performFraudCheck(request), 
                ioExecutor
        );

        CompletableFuture<Boolean> balanceCheckFuture = CompletableFuture.supplyAsync(
                () -> externalServices.checkAccountBalance(request), 
                ioExecutor
        );

        // 2. Combine results (thenCombine)
        // This waits for BOTH fraudCheckFuture AND balanceCheckFuture to finish.
        return fraudCheckFuture.thenCombineAsync(balanceCheckFuture, (isFraudSafe, hasFunds) -> {
            if (!isFraudSafe) {
                throw new RuntimeException("Payment rejected due to Fraud rules");
            }
            if (!hasFunds) {
                throw new RuntimeException("Payment rejected due to Insufficient Funds");
            }
            return request; // Both passed, pass the request down the chain
            
        }, ioExecutor)
        
        // 3. Compose (thenCompose) - Used when chaining a future that returns ANOTHER future.
        // Or in this case, thenApplyAsync since processWithAcquiringBank is synchronous but we want it async.
        .thenApplyAsync(validRequest -> externalServices.processWithAcquiringBank(validRequest), ioExecutor)
        
        // 4. Handle success AND failure (whenComplete)
        // Fire-and-forget notification
        .whenCompleteAsync((bankRef, throwable) -> {
            if (throwable != null) {
                log.error("Payment flow failed for {}: {}", request.getTransactionId(), throwable.getMessage());
                externalServices.sendUserNotification(request, "FAILED");
            } else {
                log.info("Payment flow succeeded for {}. Ref: {}", request.getTransactionId(), bankRef);
                externalServices.sendUserNotification(request, "SUCCESS");
            }
        }, ioExecutor)
        
        // 5. Exception Recovery (exceptionally)
        // If an exception occurs anywhere in the chain, this block catches it and returns a fallback value
        // to the caller, preventing the future from propagating the raw exception.
        .exceptionally(throwable -> {
            return "ERROR_REF_GENERATED"; 
        });
    }
}
