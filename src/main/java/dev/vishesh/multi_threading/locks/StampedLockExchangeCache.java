package dev.vishesh.multi_threading.locks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.StampedLock;

/**
 * StampedLock approach (Java 8+).
 * SDE-2/3 Concept: The highest performance lock for read-heavy workloads.
 * ReentrantReadWriteLock can suffer from "Writer Starvation" (writers wait forever if readers keep coming).
 * StampedLock solves this using "Optimistic Reading".
 */
public class StampedLockExchangeCache implements ExchangeRateCache {
    private static final Logger log = LoggerFactory.getLogger(StampedLockExchangeCache.class);
    private final Map<String, Double> rates = new HashMap<>();
    
    private final StampedLock lock = new StampedLock();

    public StampedLockExchangeCache() {
        rates.put("USD/EUR", 0.92);
    }

    @Override
    public Double getRate(String currencyPair) {
        // 1. OPTIMISTIC READ: Does not block writers at all! It just returns a "stamp" (version).
        long stamp = lock.tryOptimisticRead();
        
        Double rate = rates.get(currencyPair);
        try { Thread.sleep(5); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // 2. Validate the stamp. If a writer acquired a write lock after we got our stamp,
        // this validation will fail (return false).
        if (!lock.validate(stamp)) {
            // 3. Fallback to Pessimistic Read Lock (like ReentrantReadWriteLock)
            stamp = lock.readLock();
            try {
                rate = rates.get(currencyPair);
            } finally {
                lock.unlockRead(stamp);
            }
        }
        
        return rate;
    }

    @Override
    public void updateRate(String currencyPair, Double rate) {
        // Write locks are always pessimistic and exclusive, but return a stamp to unlock.
        long stamp = lock.writeLock();
        try {
            log.info("[Stamped] Updating {} to {}", currencyPair, rate);
            rates.put(currencyPair, rate);
            try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        } finally {
            lock.unlockWrite(stamp);
        }
    }
}
