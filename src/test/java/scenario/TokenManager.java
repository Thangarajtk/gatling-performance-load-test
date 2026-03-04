package scenario;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicReference;

/**
 * TokenManager - Thread-safe token storage and management using AtomicReference.
 * Implements singleton pattern for centralized token management across scenarios.
 * Uses AtomicReference for lock-free thread-safe operations.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TokenManager {

    private static volatile TokenManager instance;

    // AtomicReference for thread-safe token storage
    private final AtomicReference<String> tokenStorage = new AtomicReference<>(null);

    // AtomicReference for token timestamp
    private final AtomicReference<Long> tokenTimestamp = new AtomicReference<>(0L);

    private static final long TOKEN_EXPIRY_MS = 3600000; // 1 hour

    /**
     * Get singleton instance using double-checked locking
     */
    public static TokenManager getInstance() {
        if (instance == null) {
            synchronized (TokenManager.class) {
                if (instance == null) {
                    instance = new TokenManager();
                    log.debug("TokenManager singleton instance created");
                }
            }
        }
        return instance;
    }

    /**
     * Set/store authentication token
     * Thread-safe using AtomicReference
     */
    public void setToken(String token) {
        if (token == null || token.isEmpty()) {
            log.warn("Attempting to set null or empty token");
            return;
        }

        tokenStorage.set(token);
        tokenTimestamp.set(System.currentTimeMillis());
        log.debug("Token stored successfully");
    }

    /**
     * Get current authentication token
     * Returns null if token is expired or not set
     */
    public String getToken() {
        String token = tokenStorage.get();

        if (token == null || token.isEmpty()) {
            log.debug("No token available in TokenManager");
            return null;
        }

        if (isTokenExpired()) {
            log.debug("Token has expired");
            clearToken();
            return null;
        }

        log.debug("Returning valid stored token");
        return token;
    }

    /**
     * Get token without checking expiry
     * Useful when you need the raw token value
     */
    public String getRawToken() {
        return tokenStorage.get();
    }

    /**
     * Check if token is currently cached and valid
     */
    public boolean hasValidToken() {
        String token = tokenStorage.get();
        if (token == null || token.isEmpty()) {
            return false;
        }
        return !isTokenExpired();
    }

    /**
     * Clear/remove stored token
     * Thread-safe operation using AtomicReference
     */
    public void clearToken() {
        tokenStorage.set(null);
        tokenTimestamp.set(0L);
        log.debug("Token cleared from TokenManager");
    }

    /**
     * Check if token has expired based on timestamp
     */
    private boolean isTokenExpired() {
        Long timestamp = tokenTimestamp.get();
        if (timestamp == null || timestamp == 0) {
            return true;
        }
        return System.currentTimeMillis() - timestamp > TOKEN_EXPIRY_MS;
    }

    /**
     * Get token age in milliseconds
     */
    public long getTokenAge() {
        Long timestamp = tokenTimestamp.get();
        if (timestamp == null || timestamp == 0) {
            return -1;
        }
        return System.currentTimeMillis() - timestamp;
    }

    /**
     * Get remaining token validity in milliseconds
     */
    public long getTokenRemainingValidity() {
        long age = getTokenAge();
        if (age < 0) {
            return 0;
        }
        long remaining = TOKEN_EXPIRY_MS - age;
        return remaining > 0 ? remaining : 0;
    }

    /**
     * Reset token manager to initial state
     */
    public void reset() {
        tokenStorage.set(null);
        tokenTimestamp.set(0L);
        log.debug("TokenManager reset to initial state");
    }

    /**
     * Get token expiry time in milliseconds
     */
    public static long getTokenExpiryMs() {
        return TOKEN_EXPIRY_MS;
    }
}

