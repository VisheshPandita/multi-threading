package dev.vishesh.multi_threading.locks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * ReadWriteLock approach.
 * SDE-2 Concept: Crucial for Read-Heavy workloads (99% reads, 1% writes).
 * Multiple threads can hold the Read lock simultaneously.
 * The Write lock is exclusive (blocks all readers and other writers).
 */
public class ReadWriteLockExchangeCache implements ExchangeRateCache {
    private static final Logger log = LoggerFactory.getLogger(ReadWriteLockExchangeCache.class);
    private final Map<String, Double> rates = new HashMap<>();
    
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();

    public ReadWriteLockExchangeCache() {
        rates.put("USD/EUR", 0.92);
    }

    @Override
    public Double getRate(String currencyPair) {
        rwLock.readLock().lock(); // Multiple threads can enter this section concurrently!
        try {
            try { Thread.sleep(5); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            return rates.get(currencyPair);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    @Override
    public void updateRate(String currencyPair, Double rate) {
        rwLock.writeLock().lock(); // Blocks everyone else until the update is complete
        try {
            log.info("[ReadWrite] Updating {} to {}", currencyPair, rate);
            rates.put(currencyPair, rate);
            try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        } finally {
            rwLock.writeLock().unlock();
        }
    }
}
