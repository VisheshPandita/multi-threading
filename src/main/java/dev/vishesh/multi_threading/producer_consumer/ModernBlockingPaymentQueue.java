package dev.vishesh.multi_threading.producer_consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Modern, SDE-2/Production standard approach using java.util.concurrent.
 * In production, you almost NEVER write raw wait()/notify() loops.
 * BlockingQueue handles all the locking, conditions, and spurious wakeups internally safely.
 */
public class ModernBlockingPaymentQueue implements PaymentEventQueue {
    private static final Logger log = LoggerFactory.getLogger(ModernBlockingPaymentQueue.class);
    
    // Concept: ArrayBlockingQueue is a bounded, thread-safe queue backed by an array.
    // It uses ReentrantLock and Condition internally to manage waiting threads efficiently.
    private final BlockingQueue<RawPaymentEvent> queue;

    public ModernBlockingPaymentQueue(int capacity) {
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    @Override
    public void produce(RawPaymentEvent event) throws InterruptedException {
        // put() blocks automatically if the queue is full.
        queue.put(event);
        log.info("Produced (Modern): {}. Queue size: {}", event, queue.size());
    }

    @Override
    public RawPaymentEvent consume() throws InterruptedException {
        // take() blocks automatically if the queue is empty.
        RawPaymentEvent event = queue.take();
        log.info("Consumed (Modern): {}. Queue size: {}", event, queue.size());
        return event;
    }
}
