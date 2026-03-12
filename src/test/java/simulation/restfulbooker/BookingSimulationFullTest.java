package simulation.restfulbooker;

import lombok.extern.slf4j.Slf4j;
import simulation.BaseSimulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import protocol.HttpProtocolBuilderFactory;
import scenario.BookingScenarios;
import scenario.TokenManager;

import static config.ConfigProperties.CONFIG_PROPERTIES;
import static io.gatling.javaapi.core.CoreDsl.*;

/**
 * Full load test for the Booking API covering the complete booking workflow.
 *
 * <p>Scenario steps executed by each virtual user:
 * <ol>
 *   <li>GET    /booking        — retrieve all booking IDs</li>
 *   <li>POST   /booking        — create a new booking</li>
 *   <li>GET    /booking/{id}   — retrieve the newly created booking</li>
 *   <li>POST   /auth           — obtain an auth token</li>
 *   <li>DELETE /booking/{id}   — delete the booking using the auth token</li>
 * </ol>
 *
 * <p>A configurable think time is applied between steps to simulate realistic
 * user pacing. A 5-second quiet period precedes virtual-user injection to allow
 * the target system to reach a stable state.
 *
 * <p>The injection strategy is driven by the {@code -DinjectionType} Maven CLI
 * parameter (default: {@code AT_ONCE}). Supported values:
 * <ul>
 *   <li>{@code AT_ONCE}  — injects all {@code userCount} users simultaneously</li>
 *   <li>{@code RAMP}     — ramps {@code userCount} users linearly over
 *                          {@code rampDuration} seconds</li>
 *   <li>{@code CONSTANT} — sustains a constant arrival rate of {@code userCount}
 *                          users/sec for {@code testDuration} seconds</li>
 * </ul>
 *
 * <p>All load parameters are read from {@code application.properties} at
 * field-declaration time. This is intentional: Gatling calls {@code setUp()}
 * inside the instance initializer, which runs during object construction —
 * before the engine invokes {@link #before()}. Reading config at the field
 * level ensures {@code setUp()} always receives the correct values.
 *
 * <p>Run with:
 * <pre>
 *   # Default AT_ONCE injection
 *   mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulationFullTest
 *
 *   # RAMP injection
 *   mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulationFullTest \
 *       -DinjectionType=RAMP
 *
 *   # CONSTANT injection
 *   mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulationFullTest \
 *       -DinjectionType=CONSTANT
 * </pre>
 */
@Slf4j
public class BookingSimulationFullTest extends BaseSimulation {

    // Configuration is loaded at field-declaration time so that setUp(),
    // called in the instance initializer below, always sees the correct values.
    private final int    userCount     = CONFIG_PROPERTIES.bookingApiUsers();
    private final int    rampDuration  = CONFIG_PROPERTIES.bookingApiRampDurationSeconds();
    private final int    testDuration  = CONFIG_PROPERTIES.bookingApiTestDurationSeconds();
    private final int    thinkTime     = CONFIG_PROPERTIES.bookingApiThinkTimeSeconds();
    private final String authUsername  = CONFIG_PROPERTIES.bookingApiAuthUsername();
    private final String authPassword  = CONFIG_PROPERTIES.bookingApiAuthPassword();

    private final HttpProtocolBuilder httpProtocol = HttpProtocolBuilderFactory.bookingApiProtocol();

    {
        setUp(
                buildPopulation(
                        BookingScenarios.fullBookingScenario(authUsername, authPassword, thinkTime),
                        userCount,
                        rampDuration,
                        testDuration
                ).protocols(httpProtocol)
        ).maxDuration(testDuration);
    }

    /**
     * Resets the shared {@link TokenManager} before execution begins and logs
     * the active load configuration. Runs after construction but before the
     * first virtual user is injected.
     */
    @Override
    public void before() {
        super.before();
        TokenManager.getInstance().reset();
        log.info("Load profile — injectionType: {}, users: {}, ramp: {}s, duration: {}s, think: {}s",
                System.getProperty("injectionType", "AT_ONCE"),
                userCount, rampDuration, testDuration, thinkTime);
    }
}