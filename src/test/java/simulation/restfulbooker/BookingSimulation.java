package simulation.restfulbooker;

import simulation.BaseSimulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import protocol.HttpProtocolBuilderFactory;
import scenario.BookingScenarios;

/**
 * Smoke / configurable single-scenario test for the Booking API.
 *
 * <p>Executes the {@link BookingScenarios#simpleBookingScenario()} chain:
 * <ol>
 *   <li>GET /booking — retrieve all booking IDs</li>
 * </ol>
 *
 * <p>The injection strategy is driven by the {@code -DinjectionType} Maven CLI
 * parameter (default: {@code AT_ONCE}). Supported values:
 * <ul>
 *   <li>{@code AT_ONCE}  — all users injected simultaneously</li>
 *   <li>{@code RAMP}     — users ramped linearly over {@code rampDuration} seconds</li>
 *   <li>{@code CONSTANT} — steady arrival rate for {@code testDuration} seconds</li>
 * </ul>
 *
 * <p>Intended to verify baseline API availability and response validity before
 * running full load tests. Fails fast on any HTTP error or failed assertion so
 * pipeline gates can catch regressions early.
 *
 * <p>Run with:
 * <pre>
 *   # Default smoke — single AT_ONCE user
 *   mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulation
 *
 *   # Ramp 10 users over 30 seconds
 *   mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulation \
 *       -DinjectionType=RAMP -DuserCount=10 -DrampDuration=30
 * </pre>
 */
public class BookingSimulation extends BaseSimulation {

    // Injection parameters — resolved at field-declaration time so that setUp(),
    // called in the instance initializer below, always sees the correct values.
    private final int userCount    = Integer.getInteger("userCount", 1);
    private final int rampDuration = Integer.getInteger("rampDuration", 10);
    private final int testDuration = Integer.getInteger("testDuration", 30);

    private final HttpProtocolBuilder httpProtocol = HttpProtocolBuilderFactory.bookingApiProtocol();

    {
        setUp(
                buildPopulation(BookingScenarios.simpleBookingScenario(), userCount, rampDuration, testDuration)
                        .protocols(httpProtocol)
        );
    }
}