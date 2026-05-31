package dev.vishesh.multi_threading.fork_join_pool;

public class Asset {
    private final String id;
    private final double quantity;
    private final double currentPrice;

    public Asset(String id, double quantity, double currentPrice) {
        this.id = id;
        this.quantity = quantity;
        this.currentPrice = currentPrice;
    }

    public double calculateValue() {
        // Simulating a slightly complex calculation (e.g., applying dynamic FX rates, risk weights)
        // We use a small sleep to simulate CPU work so the ForkJoinPool actually has work to distribute.
        try {
            // Very small sleep to simulate a CPU-bound operation like a Monte Carlo simulation step
            Thread.sleep(1); 
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return quantity * currentPrice;
    }
}
