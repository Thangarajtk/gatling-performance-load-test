package scenario;

import constants.Constants;
import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.FeederBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import lombok.extern.slf4j.Slf4j;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Reusable scenario chains and scenario builders for the Booking API.
 *
 * <p>Chains are composed into higher-level {@link ScenarioBuilder}s at the bottom
 * of this class. Simulation classes reference the builders directly, keeping load
 * profile configuration (user counts, durations) separate from scenario logic.
 *
 * <p>Session variable dependencies across chains:
 * <ul>
 *   <li>{@link Constants#SESSION_BOOKING_ID} — written by {@link #createNewBooking()},
 *       read by {@link #getNewlyCreatedBooking()} and {@link #deleteNewlyCreatedBooking()}</li>
 *   <li>{@link Constants#SESSION_AUTH_TOKEN} — written by {@link #authenticate},
 *       read by {@link #deleteNewlyCreatedBooking()}</li>
 * </ul>
 */
@Slf4j
public class BookingScenarios {

    private static final FeederBuilder.FileBased<Object> jsonFeeder =
            jsonFile(Constants.FEEDER_CREATE_BOOKING).random();

    // ── Chains ────────────────────────────────────────────────────────────────

    /**
     * {@code POST /auth} — obtains an auth token and stores it in the session
     * and in {@link TokenManager}.
     */
    public static ChainBuilder authenticate(String username, String password) {
        return AuthScenario.authenticateAndGetToken(username, password);
    }

    /**
     * {@code GET /booking} — retrieves all booking IDs. Asserts HTTP 200.
     */
    public static ChainBuilder getAllBookingIds() {
        return exec(http(Constants.REQUEST_GET_ALL_BOOKINGS)
                .get(Constants.ENDPOINT_BOOKING)
                .check(status().is(200)));
    }

    /**
     * {@code POST /booking} — creates a new booking using a random record from
     * the JSON feeder. Saves the returned {@code bookingid} to the session as
     * {@link Constants#SESSION_BOOKING_ID}.
     */
    public static ChainBuilder createNewBooking() {
        return feed(jsonFeeder)
                .exec(http(Constants.REQUEST_CREATE_BOOKING)
                        .post(Constants.ENDPOINT_BOOKING)
                        .body(ElFileBody(Constants.TEMPLATE_NEW_BOOKING)).asJson()
                        .check(status().is(200))
                        .check(jmesPath("bookingid").saveAs(Constants.SESSION_BOOKING_ID)))
                .exec(session -> {
                    log.debug("Booking created, id: {}", session.getString(Constants.SESSION_BOOKING_ID));
                    return session;
                });
    }

    /**
     * {@code GET /booking/{id}} — retrieves the booking created in
     * {@link #createNewBooking()}. Requires {@link Constants#SESSION_BOOKING_ID} in session.
     */
    public static ChainBuilder getNewlyCreatedBooking() {
        return exec(http(Constants.REQUEST_GET_BOOKING)
                .get(Constants.ENDPOINT_BOOKING + "/#{" + Constants.SESSION_BOOKING_ID + "}")
                .check(status().is(200)));
    }

    /**
     * {@code DELETE /booking/{id}} — deletes the booking created in
     * {@link #createNewBooking()}. Requires {@link Constants#SESSION_BOOKING_ID} and
     * {@link Constants#SESSION_AUTH_TOKEN} in session. Sends the token as a cookie
     * as required by the Restful Booker API.
     */
    public static ChainBuilder deleteNewlyCreatedBooking() {
        return exec(http(Constants.REQUEST_DELETE_BOOKING)
                .delete(Constants.ENDPOINT_BOOKING + "/#{" + Constants.SESSION_BOOKING_ID + "}")
                .header("Cookie", "token=#{" + Constants.SESSION_AUTH_TOKEN + "}")
                .check(status().is(201)));
    }

    // ── Scenarios ─────────────────────────────────────────────────────────────

    /**
     * Smoke scenario — a single {@code GET /booking} call.
     * Used to verify baseline API availability before load tests are triggered.
     */
    public static ScenarioBuilder simpleBookingScenario() {
        return scenario("Booking Smoke Test")
                .exec(getAllBookingIds());
    }

    /**
     * Full load scenario — executes the complete booking workflow in a loop:
     * <ol>
     *   <li>GET    /booking      — list all bookings</li>
     *   <li>POST   /booking      — create a booking</li>
     *   <li>GET    /booking/{id} — retrieve the booking</li>
     *   <li>POST   /auth         — obtain auth token</li>
     *   <li>DELETE /booking/{id} — delete the booking</li>
     * </ol>
     *
     * @param username  credential passed to the auth chain
     * @param password  credential passed to the auth chain
     * @param thinkTime pause in seconds applied between each step
     */
    public static ScenarioBuilder fullBookingScenario(String username, String password, int thinkTime) {
        return scenario("Full Booking Workflow")
                .forever().on(
                        exec(getAllBookingIds())
                                .pause(thinkTime)
                                .exec(createNewBooking())
                                .pause(thinkTime)
                                .exec(getNewlyCreatedBooking())
                                .pause(thinkTime)
                                .exec(authenticate(username, password))
                                .pause(thinkTime)
                                .exec(deleteNewlyCreatedBooking())
                );
    }
}
