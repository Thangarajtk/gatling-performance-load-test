package simulation.restfulbooker;

import simulation.BaseSimulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import protocol.HttpProtocolBuilderFactory;
import scenario.BookingScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;

/**
 * Smoke test for the Booking API.
 *
 * <p>Injects a single virtual user with no ramp-up, executing the
 * {@link BookingScenarios#simpleBookingScenario()} chain:
 * <ol>
 *   <li>GET /booking — retrieve all booking IDs</li>
 * </ol>
 *
 * <p>Intended to verify baseline API availability and response validity
 * before running full load tests. Fails fast on any HTTP error or
 * failed assertion so pipeline gates can catch regressions early.
 *
 * <p>Run with:
 * <pre>
 *   mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulation
 * </pre>
 */
public class BookingSimulation extends BaseSimulation {

    private final HttpProtocolBuilder httpProtocol = HttpProtocolBuilderFactory.bookingApiProtocol();

    {
        setUp(
                BookingScenarios.simpleBookingScenario()
                        .injectOpen(atOnceUsers(1))
                        .protocols(httpProtocol)
        );
    }
}
