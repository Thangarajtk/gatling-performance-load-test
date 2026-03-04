package scenario;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.FeederBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import lombok.extern.slf4j.Slf4j;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Booking API scenario building class.
 * Contains reusable chains and scenarios for booking API tests.
 * Separates scenario definition from simulation test configuration.
 * Uses AuthScenario for API authentication calls.
 */
@Slf4j
public class BookingScenarios {

    private static final FeederBuilder.FileBased<Object> jsonFeeder =
        jsonFile("testdata/booking/createNewBooking.json").random();

    /**
     * Authenticate and obtain auth token from API
     */
    public static ChainBuilder authenticate(String username, String password) {
        return AuthScenario.authenticateAndGetToken(username, password);
    }

    // ...existing code...
    /**
     * Get all booking IDs
     */
    public static ChainBuilder getAllBookingIds() {
        return exec(http("Get all booking ids")
                .get("/booking")
                .check(status().is(200)));
    }

    /**
     * Create a new booking
     */
    public static ChainBuilder createNewBooking() {
        return feed(jsonFeeder)
                .exec(http("Create new booking")
                        .post("/booking")
                        .body(ElFileBody("testdata/booking/newBookingTemplate.json")).asJson()
                        .check(jmesPath("bookingid").saveAs("newbookingid"))
                        .check(status().is(200)))
                .exec(session -> {
                    log.debug("New booking created with ID: {}", session.getString("newbookingid"));
                    return session;
                });
    }

    /**
     * Get newly created booking by ID
     */
    public static ChainBuilder getNewlyCreatedBooking() {
        return exec(http("Get newly created booking by id")
                .get("/booking/#{newbookingid}")
                .check(status().is(200)));
    }

    /**
     * Delete newly created booking by ID
     */
    public static ChainBuilder deleteNewlyCreatedBooking() {
        return exec(http("Delete booking by id")
                .delete("/booking/#{newbookingid}")
                .header("Authorization", "Basic #{authToken}")
                .check(status().is(200)));
    }

    /**
     * Simple booking scenario - get all bookings
     */
    public static ScenarioBuilder simpleBookingScenario() {
        return scenario("Booking Test")
                .exec(getAllBookingIds());
    }

    /**
     * Full booking workflow scenario - list, create, retrieve, and delete bookings
     */
    public static ScenarioBuilder fullBookingScenario(String username, String password, int thinkTime) {
        return scenario("Booking Test - Simulation")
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

