package scenario;

import io.gatling.javaapi.core.ChainBuilder;
import lombok.extern.slf4j.Slf4j;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * AuthScenario class responsible for authentication API calls.
 * Handles HTTP requests to obtain authentication tokens from the API.
 */
@Slf4j
public class AuthScenario {

    /**
     * Create authentication chain that calls /auth endpoint
     * Saves token to session for use in subsequent requests
     */
    public static ChainBuilder authenticateAndGetToken(String username, String password) {
        return exec(http("Authenticate")
                .post("/auth")
                .body(StringBody("{\n" +
                        "\"username\" : \"" + username + "\",\n" +
                        "\"password\" : \"" + password + "\"\n" +
                        "}"))
                .check(jmesPath("token").saveAs("authToken"))
                .check(status().is(200)))
                .exec(session -> {
                    String token = session.getString("authToken");
                    log.debug("Authentication successful, token obtained: {}", token != null);

                    // Store token in TokenManager for reuse across scenarios
                    if (token != null) {
                        TokenManager.getInstance().setToken(token);
                    }

                    return session;
                });
    }

    /**
     * Authenticate without storing token in session
     * Useful for standalone auth calls
     */
    public static ChainBuilder authenticateOnly(String username, String password) {
        return exec(http("Authenticate")
                .post("/auth")
                .body(StringBody("{\n" +
                        "\"username\" : \"" + username + "\",\n" +
                        "\"password\" : \"" + password + "\"\n" +
                        "}"))
                .check(status().is(200)))
                .exec(session -> {
                    String token = session.getString("authToken");
                    if (token != null) {
                        TokenManager.getInstance().setToken(token);
                        log.debug("Token stored in TokenManager");
                    }
                    return session;
                });
    }

    /**
     * Authenticate and save token to session variable for current request chain
     * This keeps token in session scope while also storing in TokenManager
     */
    public static ChainBuilder authenticateWithSessionStorage(String username, String password) {
        return authenticateAndGetToken(username, password);
    }

    /**
     * Use stored token from TokenManager in header
     * Call this after initial authentication to reuse token
     */
    public static ChainBuilder withStoredToken() {
        return exec(session -> {
            String token = TokenManager.getInstance().getToken();
            if (token != null) {
                log.debug("Using stored token from TokenManager");
                return session.set("storedToken", token);
            }
            log.warn("No token available in TokenManager");
            return session;
        });
    }
}

