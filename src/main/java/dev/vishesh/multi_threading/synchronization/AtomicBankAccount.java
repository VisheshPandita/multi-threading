package dev.vishesh.multi_threading.synchronization;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Demonstrates Lock-Free Concurrency.
 * Uses Compare-And-Swap (CAS) instructions at the CPU level.
 * Highly performant for counters and simple state updates as threads do not get blocked/suspended.
 */
public class AtomicBankAccount implements BankAccount {
    
    // Concept: Atomic variables guarantee that operations happen atomically without traditional locks.
    private final AtomicLong balance;

    public AtomicBankAccount(long initialBalance) {
        this.balance = new AtomicLong(initialBalance);
    }

    @Override
    public void deposit(long amount) {
        // Concept: lock-free update using CAS
        balance.addAndGet(amount);
    }

    @Override
    public boolean withdraw(long amount) {
        // Lock-free safe withdrawal using CAS loop
        while (true) {
            long currentBalance = balance.get();
            if (currentBalance >= amount) {
                // compareAndSet (CAS): If current memory value is exactly 'currentBalance',
                // update it to 'currentBalance - amount'. If not, someone else changed it, so retry.
                if (balance.compareAndSet(currentBalance, currentBalance - amount)) {
                    // Simulating processing time - note that unlike locks, 
                    // other threads are NOT blocked while we are sleeping here.
                    try { Thread.sleep(10); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    return true;
                }
            } else {
                return false; // Insufficient funds
            }
        }
    }

    @Override
    public long getBalance() {
        return balance.get();
    }
}
