package exceptions;

/**
 * Unchecked exception for unrecoverable load test failures.
 *
 * <p>Thrown only from configuration and setup code — never from inside a
 * Gatling session lambda. Throwing inside a session lambda runs on the virtual
 * user thread and would silently mark that user as failed rather than halting
 * the simulation with a clear error.
 *
 * <p>Current throw sites:
 * <ul>
 *   <li>{@code HttpProtocolBuilderFactory.bookingApiProtocol()} — when the
 *       configured base URL is blank, which makes the simulation impossible
 *       to run correctly.</li>
 * </ul>
 */
public class LoadTestException extends RuntimeException {

    public LoadTestException(String message) {
        super(message);
    }

    public LoadTestException(String message, Throwable cause) {
        super(message, cause);
    }
}