package dev.vishesh.multi_threading.coordination;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(6)
public class CoordinationDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CoordinationDemoRunner.class);

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Thread Coordination Demo ==========");

        log.info("\n--- 1. CountDownLatch Demo ---");
        HighValueWithdrawalProcessor withdrawalProcessor = new HighValueWithdrawalProcessor();
        withdrawalProcessor.processWithdrawal("TXN-987654");
        withdrawalProcessor.shutdown();

        // Small pause for cleaner logs
        Thread.sleep(1000);

        log.info("\n--- 2. CyclicBarrier Demo ---");
        EodReconciliationManager reconciliationManager = new EodReconciliationManager();
        reconciliationManager.runEndOfDayReconciliation();

        log.info("========== Thread Coordination Demo Completed ==========\n");
    }
}