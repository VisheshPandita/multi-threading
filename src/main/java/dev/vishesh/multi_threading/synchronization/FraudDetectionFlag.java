package dev.vishesh.multi_threading.synchronization;

/**
 * Demonstrates the 'volatile' keyword.
 * Volatile guarantees visibility of changes across threads.
 * It prevents the CPU from caching the variable locally in a thread's registers.
 * When one thread changes a volatile variable, all other threads immediately see the change.
 */
public class FraudDetectionFlag {
    
    // Concept: Without 'volatile', the processing threads might cache 'fraudDetectionEnabled' 
    // as 'false' and never see the change when the admin thread sets it to 'true'.
    private volatile boolean fraudDetectionEnabled = false;

    public void enableFraudDetection() {
        this.fraudDetectionEnabled = true;
    }

    public void disableFraudDetection() {
        this.fraudDetectionEnabled = false;
    }

    public boolean isFraudDetectionEnabled() {
        return fraudDetectionEnabled;
    }
}
