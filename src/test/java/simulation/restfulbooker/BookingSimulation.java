package simulation.restfulbooker;

import simulation.BaseSimulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import protocol.HttpProtocolBuilderFactory;
import scenario.BookingScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;

/**
 * Simple booking API simulation test.
 * Tests basic functionality: fetch all bookings.
 * Configuration parameters are loaded from application.properties.
 * <p>
 * Run with: mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulation
 */
public class BookingSimulation extends BaseSimulation {

    private final HttpProtocolBuilder httpProtocol = HttpProtocolBuilderFactory.bookingApiProtocol();

    {
        setUp(
                BookingScenarios.simpleBookingScenario()
                        .injectOpen(atOnceUsers(1))
        ).protocols(httpProtocol);
    }

}
