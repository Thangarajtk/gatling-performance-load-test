package simulation.restfulbooker;

import lombok.extern.slf4j.Slf4j;
import simulation.BaseSimulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import protocol.HttpProtocolBuilderFactory;
import scenario.TokenManager;
import scenario.BookingScenarios;

import static config.ConfigProperties.CONFIG_PROPERTIES;
import static io.gatling.javaapi.core.CoreDsl.*;

/**
 * Full booking API simulation test.
 * Tests complete booking workflow: list bookings, create booking, retrieve, and delete.
 * Configuration parameters are loaded from application.properties.
 * <p>
 * Run with: mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulationFullTest
 */
@Slf4j
public class BookingSimulationFullTest extends BaseSimulation {

    private static final int DEFAULT_THINK_TIME = 2;
    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "password123";

    private int userCount = 5;
    private int rampDuration = 10;
    private int testDuration = 20;
    private int thinkTime = DEFAULT_THINK_TIME;
    private String authUsername = DEFAULT_USERNAME;
    private String authPassword = DEFAULT_PASSWORD;

    private final HttpProtocolBuilder httpProtocol = HttpProtocolBuilderFactory.bookingApiProtocol();
    private final TokenManager tokenManager = TokenManager.getInstance();

    {
        setUp(
                BookingScenarios.fullBookingScenario(authUsername, authPassword, thinkTime)
                        .injectOpen(
                                nothingFor(5),
                                rampUsers(userCount).during(rampDuration)
                        ).protocols(httpProtocol)
        ).maxDuration(testDuration);
    }

    @Override
    public void before() {
        super.before();
        // Load configuration values
        userCount = CONFIG_PROPERTIES.bookingApiUsers();
        rampDuration = CONFIG_PROPERTIES.bookingApiRampDurationSeconds();
        testDuration = CONFIG_PROPERTIES.bookingApiTestDurationSeconds();
        thinkTime = CONFIG_PROPERTIES.bookingApiThinkTimeSeconds();
        authUsername = CONFIG_PROPERTIES.bookingApiAuthUsername();
        authPassword = CONFIG_PROPERTIES.bookingApiAuthPassword();

        // Reset TokenManager for fresh test run
        tokenManager.reset();

        log.info("Booking API Load Test Configuration:");
        log.info("  - Users: {}", userCount);
        log.info("  - Ramp Duration: {} seconds", rampDuration);
        log.info("  - Test Duration: {} seconds", testDuration);
        log.info("  - Think Time: {} seconds", thinkTime);
    }

}
