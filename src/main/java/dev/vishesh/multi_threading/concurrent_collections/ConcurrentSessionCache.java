package dev.vishesh.multi_threading.concurrent_collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demonstrates ConcurrentHashMap.
 * SDE-2 Concept: Lock Striping (in Java 7) / CAS & Synchronized Nodes (Java 8+).
 * Unlike Collections.synchronizedMap() or a Hashtable which locks the ENTIRE map for any operation,
 * ConcurrentHashMap allows concurrent reads (no locking) and concurrent writes (locks only the specific bucket/node being updated).
 */
@Service
public class ConcurrentSessionCache {
    private static final Logger log = LoggerFactory.getLogger(ConcurrentSessionCache.class);

    // Holds active payment session tokens.
    // Extremely high throughput: thousands of requests checking if a token is valid simultaneously.
    private final Map<String, String> activeSessions = new ConcurrentHashMap<>();

    public void loginUser(String userId, String token) {
        // Concept: computeIfAbsent is an atomic operation.
        // If two threads try to login the same user at the exact same millisecond, 
        // only ONE will execute the lambda. This prevents race conditions during initialization.
        activeSessions.computeIfAbsent(userId, key -> {
            log.info("[Session] Created new session for user: {}", key);
            return token;
        });
    }

    public boolean isValidSession(String userId, String tokenToCheck) {
        // Reads are lock-free and extremely fast
        String currentToken = activeSessions.get(userId);
        return tokenToCheck.equals(currentToken);
    }

    public void logoutUser(String userId) {
        activeSessions.remove(userId);
        log.info("[Session] User {} logged out.", userId);
    }
}
