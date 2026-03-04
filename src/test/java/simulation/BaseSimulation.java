package simulation;

import io.gatling.javaapi.core.Simulation;
import lombok.extern.slf4j.Slf4j;

/**
 * Base class for all Gatling simulations.
 * Provides common configuration management and logging.
 * Uses OWNER library for typed configuration access via ConfigProperties.
 */
@Slf4j
public abstract class BaseSimulation extends Simulation {

    /**
     * Called before simulation execution
     */
    @Override
    public void before() {
        log.info("Starting simulation: {}", this.getClass().getSimpleName());
    }

    /**
     * Called after simulation execution
     */
    @Override
    public void after() {
        log.info("Simulation completed: {}", this.getClass().getSimpleName());
    }
}

