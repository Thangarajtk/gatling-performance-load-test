package scenario;

import constants.Constants;
import io.gatling.javaapi.core.ChainBuilder;
import lombok.extern.slf4j.Slf4j;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Authentication chain for the {@code /auth} endpoint.
 *
 * <p>On success, the token is saved to the Gatling session under
 * {@link Constants#SESSION_AUTH_TOKEN} and stored in {@link TokenManager}
 * for reuse across subsequent requests in the same scenario chain.
 */
@Slf4j
public class AuthScenario {

    /**
     * Calls {@code POST /auth}, extracts the token from the response, saves it to
     * the Gatling session as {@link Constants#SESSION_AUTH_TOKEN}, and stores it
     * in {@link TokenManager}.
     *
     * @param username credential for the auth request body
     * @param password credential for the auth request body
     * @return a {@link ChainBuilder} that can be composed into any scenario
     */
    public static ChainBuilder authenticateAndGetToken(String username, String password) {
        return exec(http(Constants.REQUEST_AUTHENTICATE)
                .post(Constants.ENDPOINT_AUTH)
                .body(StringBody(
                        "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .check(status().is(200))
                .check(jmesPath("token").saveAs(Constants.SESSION_AUTH_TOKEN)))
                .exec(session -> {
                    String token = session.getString(Constants.SESSION_AUTH_TOKEN);
                    if (token != null) {
                        TokenManager.getInstance().setToken(token);
                    }
                    log.debug("Auth token obtained: {}", token != null);
                    return session;
                });
    }
}
