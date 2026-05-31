package dev.vishesh.multi_threading.synchronization;

public interface BankAccount {
    void deposit(long amount);
    boolean withdraw(long amount);
    long getBalance();
}
