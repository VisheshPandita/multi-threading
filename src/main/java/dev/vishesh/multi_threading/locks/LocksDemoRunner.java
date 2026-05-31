package dev.vishesh.multi_threading.locks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Order(5)
public class LocksDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(LocksDemoRunner.class);

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Locks & Types Demo ==========");

        // We will benchmark 3 types of locks under a Read-Heavy workload.
        // Scenario: A fintech gateway heavily checking FX rates (readers),
        // with occasional market updates (writers).

        testLockPerformance("ReentrantLock", new ReentrantLockExchangeCache());
        testLockPerformance("ReadWriteLock", new ReadWriteLockExchangeCache());
        testLockPerformance("StampedLock (Optimistic)", new StampedLockExchangeCache());

        log.info("========== Locks Demo Completed ==========\n");
    }

    private void testLockPerformance(String lockName, ExchangeRateCache cache) throws InterruptedException {
        log.info("--- Testing {} ---", lockName);
        ExecutorService executor = Executors.newFixedThreadPool(20);
        long startTime = System.currentTimeMillis();

        // Launch 2 writers and 100 readers
        List<Runnable> tasks = new ArrayList<>();
        
        for (int i = 0; i < 2; i++) {
            tasks.add(() -> cache.updateRate("USD/EUR", Math.random()));
        }
        
        for (int i = 0; i < 100; i++) {
            tasks.add(() -> cache.getRate("USD/EUR"));
        }

        // Shuffle tasks so reads and writes interleave
        java.util.Collections.shuffle(tasks);

        tasks.forEach(executor::submit);

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        long endTime = System.currentTimeMillis();
        log.info("{} completed in {} ms\n", lockName, (endTime - startTime));
    }
}