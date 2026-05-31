package dev.vishesh.multi_threading.producer_consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Classic approach using wait() and notifyAll().
 * This demonstrates the fundamental way threads communicate in Java.
 */
public class WaitNotifyPaymentQueue implements PaymentEventQueue {
    private static final Logger log = LoggerFactory.getLogger(WaitNotifyPaymentQueue.class);
    private final Queue<RawPaymentEvent> queue = new LinkedList<>();
    private final int capacity;

    public WaitNotifyPaymentQueue(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public synchronized void produce(RawPaymentEvent event) throws InterruptedException {
        // Concept: Use 'while' instead of 'if' to handle Spurious Wakeups.
        // A thread might wake up from wait() without being notified, so we MUST re-check the condition.
        while (queue.size() == capacity) {
            log.debug("Queue FULL. Producer waiting...");
            wait(); // Releases the intrinsic lock and pauses the thread
        }

        queue.add(event);
        log.info("Produced: {}. Queue size: {}", event, queue.size());
        
        // Concept: notifyAll() wakes up all waiting threads (consumers and producers).
        // notify() wakes up a single random thread, which can cause deadlocks if multiple
        // producers and consumers are involved (e.g., waking up another producer by mistake).
        notifyAll(); 
    }

    @Override
    public synchronized RawPaymentEvent consume() throws InterruptedException {
        while (queue.isEmpty()) {
            log.debug("Queue EMPTY. Consumer waiting...");
            wait(); // Releases the lock and waits for a producer to notify
        }

        RawPaymentEvent event = queue.poll();
        log.info("Consumed: {}. Queue size: {}", event, queue.size());
        
        notifyAll(); // Wake up producers that might be waiting for space
        return event;
    }
}
