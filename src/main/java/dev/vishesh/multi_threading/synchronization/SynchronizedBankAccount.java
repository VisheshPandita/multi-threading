package dev.vishesh.multi_threading.synchronization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Demonstrates intrinsic locking using the 'synchronized' keyword.
 * Every object in Java has a built-in lock (monitor lock).
 */
public class SynchronizedBankAccount implements BankAccount {
    private static final Logger log = LoggerFactory.getLogger(SynchronizedBankAccount.class);
    private long balance;

    public SynchronizedBankAccount(long initialBalance) {
        this.balance = initialBalance;
    }

    // Concept: synchronized method locks on 'this' instance.
    // Only one thread can execute ANY synchronized method on this instance at a time.
    @Override
    public synchronized void deposit(long amount) {
        balance += amount;
    }

    @Override
    public boolean withdraw(long amount) {
        // Concept: synchronized block. Preferred over method if you only want to lock
        // the critical section, improving performance.
        synchronized (this) {
            if (balance >= amount) {
                // Simulating some processing time to encourage race conditions if not locked
                try { Thread.sleep(10); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                balance -= amount;
                return true;
            }
            return false;
        }
    }

    @Override
    public synchronized long getBalance() {
        return balance;
    }
}
