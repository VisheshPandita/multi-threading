package dev.vishesh.multi_threading.synchronization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Demonstrates ReentrantLock. 
 * Offers advanced features over 'synchronized', such as tryLock (non-blocking attempt),
 * fairness (longest waiting thread gets the lock next), and interruptible locks.
 */
public class ReentrantLockBankAccount implements BankAccount {
    private static final Logger log = LoggerFactory.getLogger(ReentrantLockBankAccount.class);
    private long balance;
    
    // Concept: ReentrantLock. The thread holding the lock can re-enter without deadlocking itself.
    private final Lock lock = new ReentrantLock();

    public ReentrantLockBankAccount(long initialBalance) {
        this.balance = initialBalance;
    }

    @Override
    public void deposit(long amount) {
        lock.lock(); // Blocks until lock is acquired
        try {
            balance += amount;
        } finally {
            lock.unlock(); // ALWAYS unlock in a finally block to prevent deadlocks if exception occurs
        }
    }

    @Override
    public boolean withdraw(long amount) {
        // Concept: tryLock. Useful in fintech to avoid freezing a thread indefinitely
        // if another transaction is locking the account for too long.
        try {
            if (lock.tryLock(50, TimeUnit.MILLISECONDS)) {
                try {
                    if (balance >= amount) {
                        try { Thread.sleep(10); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                        balance -= amount;
                        return true;
                    }
                    return false;
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("Could not acquire lock for withdrawal (Timeout). Try again later.");
                return false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public long getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }
}
