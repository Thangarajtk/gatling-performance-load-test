package simulation;

import io.gatling.javaapi.core.PopulationBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import lombok.extern.slf4j.Slf4j;

import static io.gatling.javaapi.core.CoreDsl.*;

/**
 * Abstract base class for all Gatling simulations in this framework.
 *
 * <p>Provides a consistent lifecycle contract: subclasses call {@code setUp()} inside
 * an instance initializer block so that Gatling registers the scenario graph during
 * object construction. The {@link #before()} and {@link #after()} hooks are then
 * invoked by the Gatling engine immediately before and after virtual-user injection,
 * and are the correct place for token resets, log output, and teardown.
 *
 * <p>Lifecycle order guaranteed by the Gatling engine:
 * <ol>
 *   <li>Object construction (instance initializer — {@code setUp()} must be called here)</li>
 *   <li>{@link #before()} — pre-run setup</li>
 *   <li>Scenario execution</li>
 *   <li>{@link #after()} — post-run teardown</li>
 * </ol>
 *
 * <p>Injection strategy is controlled via {@code -DinjectionType} Maven CLI parameter.
 * Subclasses pass their {@link ScenarioBuilder} to {@link #buildPopulation} and pass
 * the returned {@link PopulationBuilder} directly to {@code setUp()} — no
 * {@code injectOpen()} call is needed in the simulation class itself.
 *
 * <p>Supported injection types (case-insensitive, default: {@code AT_ONCE}):
 * <ul>
 *   <li>{@code AT_ONCE}  — injects all users simultaneously</li>
 *   <li>{@code RAMP}     — ramps users linearly over {@code rampDuration} seconds</li>
 *   <li>{@code CONSTANT} — sustains a constant arrival rate (users/sec)
 *                          for {@code testDuration} seconds</li>
 * </ul>
 */
@Slf4j
public abstract class BaseSimulation extends Simulation {

    /**
     * Supported virtual-user injection strategies.
     */
    public enum InjectionType {
        /** Inject all users at the same instant. */
        AT_ONCE,
        /** Linearly ramp users up over a configured duration. */
        RAMP,
        /** Sustain a constant arrival rate (users/sec) for a configured duration. */
        CONSTANT
    }

    /**
     * Wires the given scenario to the injection profile resolved from
     * {@code -DinjectionType} and returns a fully configured {@link PopulationBuilder}.
     *
     * <p>Simulations pass the result directly to {@code setUp()} — no
     * {@code injectOpen()} call is required at the simulation level:
     * <pre>
     *   setUp(buildPopulation(scenario, userCount, rampDuration, testDuration)
     *           .protocols(httpProtocol));
     * </pre>
     *
     * <p>Parameter semantics per injection type:
     * <ul>
     *   <li><b>AT_ONCE</b>  — injects {@code userCount} users simultaneously;
     *       {@code rampDuration} and {@code testDuration} are ignored.</li>
     *   <li><b>RAMP</b>     — ramps {@code userCount} users linearly over
     *       {@code rampDuration} seconds; {@code testDuration} is ignored.</li>
     *   <li><b>CONSTANT</b> — injects {@code userCount} users per second, sustained
     *       for {@code testDuration} seconds; {@code rampDuration} is ignored.</li>
     * </ul>
     *
     * @param scenario     the scenario to inject users into
     * @param userCount    total users (AT_ONCE / RAMP) or users-per-second rate (CONSTANT)
     * @param rampDuration ramp window in seconds; used only by RAMP
     * @param testDuration sustained duration in seconds; used only by CONSTANT
     * @return a {@link PopulationBuilder} ready to pass to {@code setUp()}
     * @throws IllegalArgumentException if {@code -DinjectionType} does not match a known type
     */
    protected PopulationBuilder buildPopulation(ScenarioBuilder scenario,
                                                int userCount,
                                                int rampDuration,
                                                int testDuration) {
        String raw = System.getProperty("injectionType", "AT_ONCE").trim().toUpperCase();

        InjectionType injectionType;
        try {
            injectionType = InjectionType.valueOf(raw);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown injectionType '" + raw + "'. Valid values: AT_ONCE, RAMP, CONSTANT", e);
        }

        log.info("Injection profile — type: {}, users: {}, rampDuration: {}s, testDuration: {}s",
                injectionType, userCount, rampDuration, testDuration);

        // Unreachable — every enum constant is handled above.
        return switch (injectionType) {
            case AT_ONCE -> scenario.injectOpen(
                    atOnceUsers(userCount)
            );
            case RAMP -> scenario.injectOpen(
                    rampUsers(userCount).during(rampDuration)
            );
            case CONSTANT -> scenario.injectOpen(
                    constantUsersPerSec(userCount).during(testDuration)
            );
        };
    }

    /**
     * Logs the simulation class name before execution begins.
     * Subclasses overriding this method must call {@code super.before()}.
     */
    @Override
    public void before() {
        log.info("Starting simulation: {}", this.getClass().getSimpleName());
    }

    /**
     * Logs completion after all virtual users have finished.
     * Subclasses overriding this method must call {@code super.after()}.
     */
    @Override
    public void after() {
        log.info("Simulation completed: {}", this.getClass().getSimpleName());
    }
}