package simulation;

import io.gatling.javaapi.core.Simulation;
import lombok.extern.slf4j.Slf4j;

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
 */
@Slf4j
public abstract class BaseSimulation extends Simulation {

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
