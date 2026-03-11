package enums;

/**
 * Identifies the components under test.
 * Used in {@link exceptions.LoadTestException} messages and log statements
 * to make it explicit which component a configuration failure relates to.
 * Extend with additional values as more APIs are added to the framework.
 */
public enum Components {
    BOOKING_API
}