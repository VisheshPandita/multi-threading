package dev.vishesh.multi_threading.executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Callable;

/**
 * A task representing the processing of a single payment.
 * Implements Callable to return the processed transaction and allow throwing exceptions.
 */
public class PaymentProcessorTask implements Callable<PaymentTransaction> {
    private static final Logger log = LoggerFactory.getLogger(PaymentProcessorTask.class);
    private final PaymentTransaction transaction;

    public PaymentProcessorTask(PaymentTransaction transaction) {
        this.transaction = transaction;
    }

    @Override
    public PaymentTransaction call() throws Exception {
        log.info("Processing TXN {} on thread {}", transaction.getTransactionId(), Thread.currentThread().getName());
        
        // Simulating network delay (e.g., calling an acquiring bank or a fraud service)
        Thread.sleep((long) (Math.random() * 500) + 100);

        // Simulating business logic: Fraud check
        // In a real scenario, this would be complex rules. Here, we just fail large amounts.
        if (transaction.getAmount() > 50000) {
            log.warn("TXN {} failed fraud check! Amount {} too high.", transaction.getTransactionId(), transaction.getAmount());
            transaction.setStatus("FAILED_FRAUD");
        } else {
            transaction.setStatus("SUCCESS");
        }

        return transaction;
    }
}
