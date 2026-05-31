package dev.vishesh.multi_threading.producer_consumer;

public class RawPaymentEvent {
    private final String eventId;
    private final String network; // e.g., VISA, MASTERCARD
    private final String payload;

    public RawPaymentEvent(String eventId, String network, String payload) {
        this.eventId = eventId;
        this.network = network;
        this.payload = payload;
    }

    public String getEventId() { return eventId; }
    public String getNetwork() { return network; }
    public String getPayload() { return payload; }

    @Override
    public String toString() {
        return String.format("[%s] %s", network, eventId);
    }
}
