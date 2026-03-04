package exceptions;

public class LoadTestException extends RuntimeException {

    public LoadTestException(String message) {
        super(message);
    }
    public LoadTestException(String message, Throwable cause) {
        super(message, cause);
    }
}

