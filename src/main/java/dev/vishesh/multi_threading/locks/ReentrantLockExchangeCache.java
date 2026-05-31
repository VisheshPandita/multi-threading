package dev.vishesh.multi_threading.locks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Standard ReentrantLock approach.
 * This is a pessimistic lock. If a thread is reading, no other thread can read OR write.
 * This causes a bottleneck in read-heavy scenarios like an FX rate cache.
 */
public class ReentrantLockExchangeCache implements ExchangeRateCache {
    private static final Logger log = LoggerFactory.getLogger(ReentrantLockExchangeCache.class);
    private final Map<String, Double> rates = new HashMap<>();
    
    // Concept: Fairness. 
    // new ReentrantLock(true) creates a "Fair" lock. It guarantees the longest waiting thread 
    // gets the lock next, preventing starvation. However, fair locks have lower throughput.
    private final Lock lock = new ReentrantLock(false); 

    public ReentrantLockExchangeCache() {
        rates.put("USD/EUR", 0.92);
    }

    @Override
    public Double getRate(String currencyPair) {
        lock.lock();
        try {
            // Simulate brief read time
            try { Thread.sleep(5); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            return rates.get(currencyPair);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void updateRate(String currencyPair, Double rate) {
        lock.lock();
        try {
            log.info("[Reentrant] Updating {} to {}", currencyPair, rate);
            rates.put(currencyPair, rate);
        } finally {
            lock.unlock();
        }
    }
}
