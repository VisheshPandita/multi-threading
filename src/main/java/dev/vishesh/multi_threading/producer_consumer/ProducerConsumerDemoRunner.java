package dev.vishesh.multi_threading.producer_consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Order(3)
public class ProducerConsumerDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(ProducerConsumerDemoRunner.class);

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Producer-Consumer Demo ==========");

        // We will test both the Classic (wait/notify) and Modern (BlockingQueue) approaches.
        
        log.info("--- Running Classic wait()/notify() Approach ---");
        runDemo(new WaitNotifyPaymentQueue(3)); // Small capacity to force wait states easily

        Thread.sleep(1000); // Slight pause for clean logs

        log.info("--- Running Modern BlockingQueue Approach ---");
        runDemo(new ModernBlockingPaymentQueue(3));

        log.info("========== Producer-Consumer Demo Completed ==========\n");
    }

    private void runDemo(PaymentEventQueue queue) throws InterruptedException {
        // The Producer simulates a Webhook endpoint receiving bursts of raw events from Visa/Mastercard
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 6; i++) {
                    String eventId = UUID.randomUUID().toString().substring(0, 5);
                    queue.produce(new RawPaymentEvent(eventId, i % 2 == 0 ? "VISA" : "MC", "Payload_Data"));
                    
                    // Producing faster than consuming to demonstrate the queue filling up
                    Thread.sleep(100); 
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Producer interrupted");
            }
        }, "Webhook-Producer");

        // The Consumer simulates a worker taking events, parsing them, and hitting the DB
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 6; i++) {
                    queue.consume();
                    
                    // Consuming slower than producing to force the producer to wait when the queue is full
                    Thread.sleep(300); 
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Consumer interrupted");
            }
        }, "Event-Processor");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();
    }
}