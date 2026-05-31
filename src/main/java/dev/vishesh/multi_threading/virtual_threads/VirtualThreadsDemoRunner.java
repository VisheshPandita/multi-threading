package dev.vishesh.multi_threading.virtual_threads;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import java.util.concurrent.TimeUnit;

@Component
@Order(7) // Run after all other demos
public class VirtualThreadsDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(VirtualThreadsDemoRunner.class);
    private final PaymentGatewayService paymentGatewayService;

    // Number of concurrent blocking tasks to simulate.
    // For platform threads, even 1000 can cause issues.
    // For virtual threads, 100_000+ is easily handled.
    private static final int NUMBER_OF_TASKS = 5_000; 

    public VirtualThreadsDemoRunner(PaymentGatewayService paymentGatewayService) {
        this.paymentGatewayService = paymentGatewayService;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Virtual Threads Demo ==========");

        // SDE-2/3 Concept: The problem Virtual Threads solve.
        // In highly concurrent, I/O-bound applications (like payment gateways that talk to many external APIs),
        // traditional platform threads (OS threads) are expensive. Creating 10,000+ platform threads
        // for concurrent I/O will quickly exhaust OS memory/CPU and crash the application.
        // Virtual Threads are cheap, user-mode threads managed by the JVM, which means you can have millions of them.
        // They are ideal for blocking I/O operations because when a virtual thread blocks, the underlying
        // carrier thread (a platform thread) can "unmount" the virtual thread and pick up another runnable virtual thread.
        // This makes blocking I/O extremely scalable without complex async programming.

        runDemo("Platform Threads", Executors.newFixedThreadPool(20)); // Limited platform threads
        Thread.sleep(2000); // Give some space in the logs
        runDemo("Virtual Threads", Executors.newVirtualThreadPerTaskExecutor()); // Unlimited virtual threads

        log.info("========== Virtual Threads Demo Completed ==========\n");
    }

    private void runDemo(String type, ExecutorService executor) throws InterruptedException {
        log.info("--- Running {} Demo ({} tasks) ---", type, NUMBER_OF_TASKS);
        Instant start = Instant.now();

        try (executor) { // try-with-resources to ensure executor is shut down
            IntStream.range(0, NUMBER_OF_TASKS).forEach(i -> {
                executor.submit(() -> {
                    String transactionId = type.replaceAll(" ", "") + "-TXN-" + i;
                    paymentGatewayService.processPayment(transactionId);
                });
            });
        } // Executor is automatically shutdown here

        // Need to wait for tasks to complete when using try-with-resources with an ExecutorService
        // A proper solution would be to collect all Futures and call .join() or use a CountDownLatch
        // For this demo, a simple sleep will suffice to let the tasks finish before measuring time.
        // Awaiting termination is crucial for correctness here.
        executor.awaitTermination(5, TimeUnit.MINUTES);

        Instant end = Instant.now();
        log.info("--- {} Demo finished in {} ---", type, Duration.between(start, end));
    }
}