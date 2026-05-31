package dev.vishesh.multi_threading.producer_consumer;

/**
 * Interface representing a shared buffer for Producer-Consumer.
 */
public interface PaymentEventQueue {
    void produce(RawPaymentEvent event) throws InterruptedException;
    RawPaymentEvent consume() throws InterruptedException;
}
