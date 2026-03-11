package scenario;

import constants.Constants;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Thread-safe singleton for auth token storage across concurrent virtual users.
 *
 * <p>Uses {@link AtomicReference} for lock-free reads and writes, avoiding
 * synchronization overhead under high virtual-user concurrency.
 *
 * <p>Token expiry is governed by {@link Constants#TOKEN_EXPIRY_MS}.
 *
 * <p>Call {@link #reset()} in {@code before()} at the start of each simulation
 * to ensure no stale token is carried over from a previous run.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TokenManager {

    private static volatile TokenManager instance;

    private final AtomicReference<String> token     = new AtomicReference<>();
    private final AtomicReference<Long>   timestamp = new AtomicReference<>(0L);

    /** Returns the singleton instance, creating it on first call. */
    public static TokenManager getInstance() {
        if (instance == null) {
            synchronized (TokenManager.class) {
                if (instance == null) {
                    instance = new TokenManager();
                    log.debug("TokenManager instance created");
                }
            }
        }
        return instance;
    }

    /**
     * Stores the token and records the current timestamp.
     * Ignored if the supplied token is null or blank.
     */
    public void setToken(String token) {
        if (token == null || token.isBlank()) {
            log.warn("Ignoring null/blank token");
            return;
        }
        this.token.set(token);
        this.timestamp.set(System.currentTimeMillis());
        log.debug("Token stored");
    }

    /**
     * Returns the stored token if it exists and has not expired, otherwise {@code null}.
     * Clears the token automatically on expiry.
     */
    public String getToken() {
        String stored = token.get();
        if (stored == null || stored.isBlank()) {
            return null;
        }
        if (isExpired()) {
            log.debug("Token expired — clearing");
            reset();
            return null;
        }
        return stored;
    }

    /** Returns {@code true} if a non-expired token is currently held. */
    public boolean hasValidToken() {
        return token.get() != null && !token.get().isBlank() && !isExpired();
    }

    /** Clears the token and resets the timestamp. Call in {@code before()} between runs. */
    public void reset() {
        token.set(null);
        timestamp.set(0L);
        log.debug("TokenManager reset");
    }

    private boolean isExpired() {
        long ts = timestamp.get();
        return ts == 0L || System.currentTimeMillis() - ts > Constants.TOKEN_EXPIRY_MS;
    }
}
