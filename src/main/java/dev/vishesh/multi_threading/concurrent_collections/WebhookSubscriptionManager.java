package dev.vishesh.multi_threading.concurrent_collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Demonstrates CopyOnWriteArrayList.
 * SDE-2 Concept: Optimize for "Read-Mostly" data structures.
 * 
 * Scenario: We have external merchant systems (like Shopify) subscribed to our webhooks.
 * We READ this list thousands of times a second to dispatch events.
 * We WRITE to this list very rarely (only when a merchant updates their settings).
 * 
 * If we used Collections.synchronizedList(), every webhook dispatch would bottleneck.
 * CopyOnWriteArrayList makes all reads Lock-Free. 
 * On Write, it creates a completely new copy of the underlying array, updates it, and swaps the reference.
 */
@Service
public class WebhookSubscriptionManager {
    private static final Logger log = LoggerFactory.getLogger(WebhookSubscriptionManager.class);

    // Thread-safe list optimized for reads
    private final List<String> webhookUrls = new CopyOnWriteArrayList<>();

    public WebhookSubscriptionManager() {
        webhookUrls.add("https://merchant-a.com/webhook");
        webhookUrls.add("https://merchant-b.com/webhook");
    }

    public void addSubscription(String url) {
        log.info("[Webhook] Adding new subscription: {} (This is an expensive operation!)", url);
        // This operation duplicates the entire internal array. Expensive, but acceptable if rare.
        webhookUrls.add(url);
    }

    public void dispatchEvent(String eventPayload) {
        // Concept: Safe Iteration.
        // If a standard ArrayList was modified by another thread while we were iterating over it,
        // it would throw a ConcurrentModificationException.
        // CopyOnWriteArrayList guarantees that the iterator operates on a snapshot of the array
        // as it existed when the iterator was created. No exceptions, no locks!
        for (String url : webhookUrls) {
            // Simulating fast dispatch
            log.debug("[Webhook] Dispatching event to: {}", url);
        }
    }
}
