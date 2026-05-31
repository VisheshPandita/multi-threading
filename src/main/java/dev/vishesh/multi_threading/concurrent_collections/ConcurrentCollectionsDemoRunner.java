package dev.vishesh.multi_threading.concurrent_collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Order(9)
public class ConcurrentCollectionsDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(ConcurrentCollectionsDemoRunner.class);

    private final ConcurrentSessionCache sessionCache;
    private final WebhookSubscriptionManager webhookManager;

    public ConcurrentCollectionsDemoRunner(ConcurrentSessionCache sessionCache, WebhookSubscriptionManager webhookManager) {
        this.sessionCache = sessionCache;
        this.webhookManager = webhookManager;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting Concurrent Collections Demo ==========");

        runSessionCacheDemo();
        runWebhookDemo();

        log.info("========== Concurrent Collections Demo Completed ==========\n");
    }

    private void runSessionCacheDemo() throws InterruptedException {
        log.info("\n--- 1. ConcurrentHashMap Demo ---");
        ExecutorService executor = Executors.newFixedThreadPool(10);

        // Multiple threads trying to login the SAME user concurrently.
        // Due to computeIfAbsent(), the log statement inside the cache will only print ONCE.
        for (int i = 0; i < 5; i++) {
            executor.submit(() -> sessionCache.loginUser("USER-X", "TOKEN-123"));
        }

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.SECONDS);
    }

    private void runWebhookDemo() throws InterruptedException {
        log.info("\n--- 2. CopyOnWriteArrayList Demo ---");
        ExecutorService executor = Executors.newFixedThreadPool(5);

        // 1 Thread is constantly writing (adding subscriptions)
        executor.submit(() -> {
            for (int i = 0; i < 5; i++) {
                webhookManager.addSubscription("https://new-merchant-" + i + ".com/hook");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
            }
        });

        // 4 Threads are constantly reading (dispatching events)
        // If this were an ArrayList, the iteration would crash with ConcurrentModificationException.
        // Because it's a CopyOnWriteArrayList, it iterates over safe snapshots perfectly.
        for (int i = 0; i < 4; i++) {
            executor.submit(() -> {
                for (int j = 0; j < 5; j++) {
                    webhookManager.dispatchEvent("PaymentReceived_Event");
                    try { Thread.sleep(50); } catch (InterruptedException e) {}
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.SECONDS);
    }
}