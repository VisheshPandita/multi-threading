package dev.vishesh.multi_threading.synchronization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(2) // Run after ExecutorsDemoRunner
public class SynchronizationDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(SynchronizationDemoRunner.class);

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Thread Synchronization Demo ==========");
        
        // 1. Synchronized
        runAccountTest("Synchronized", new SynchronizedBankAccount(1000));
        
        // 2. ReentrantLock
        runAccountTest("ReentrantLock", new ReentrantLockBankAccount(1000));
        
        // 3. Lock-Free (Atomic)
        runAccountTest("Atomic (Lock-Free)", new AtomicBankAccount(1000));

        // 4. Volatile Demo
        runVolatileDemo();

        log.info("========== Thread Synchronization Demo Completed ==========");
    }

    private void runAccountTest(String name, BankAccount account) throws InterruptedException {
        // We have $1000. We will try to withdraw $100 from 10 different threads.
        // The balance should safely end up at $0 without going negative.
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 15; i++) { // Trying 15 withdrawals, only 10 should succeed.
            Thread t = new Thread(() -> {
                boolean success = account.withdraw(100);
                if (success) {
                    log.info("[{}] Withdrawal $100 successful. Remaining: {}", name, account.getBalance());
                } else {
                    log.warn("[{}] Withdrawal failed. Insufficient funds.", name);
                }
            });
            threads.add(t);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join(); // Wait for all threads to finish

        log.info("[{}] Final Balance: {}\n", name, account.getBalance());
    }

    private void runVolatileDemo() throws InterruptedException {
        log.info("--- Starting Volatile Demo ---");
        FraudDetectionFlag flag = new FraudDetectionFlag();

        // Transaction Processing Thread
        Thread processor = new Thread(() -> {
            long transactionsProcessed = 0;
            // If the flag was NOT volatile, this thread might cache it as 'false' forever
            // and enter an infinite loop even when another thread sets it to true.
            while (!flag.isFraudDetectionEnabled()) {
                transactionsProcessed++;
            }
            log.info("Fraud detection triggered! Stopped processing after {} transactions.", transactionsProcessed);
        });

        processor.start();

        // Admin thread updating the flag after some time
        Thread.sleep(50); // Let it process some transactions
        log.info("Admin thread enabling fraud detection...");
        flag.enableFraudDetection();

        processor.join();
        log.info("--- Volatile Demo Completed ---\n");
    }
}