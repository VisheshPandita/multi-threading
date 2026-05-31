package dev.vishesh.multi_threading.completable_future;

public class PaymentRequest {
    private final String transactionId;
    private final String userId;
    private final double amount;

    public PaymentRequest(String transactionId, String userId, double amount) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.amount = amount;
    }

    public String getTransactionId() { return transactionId; }
    public String getUserId() { return userId; }
    public double getAmount() { return amount; }

    @Override
    public String toString() {
        return "PaymentRequest{id='" + transactionId + "', amount=" + amount + '}';
    }
}
