package constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Shared constants for the load test framework.
 *
 * <p>Centralizes every magic string and value used across scenario, protocol,
 * and utility classes so that a change to an endpoint path, session key, or
 * request label only needs to happen in one place.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {

    // ── API endpoints ─────────────────────────────────────────────────────────

    public static final String ENDPOINT_AUTH    = "/auth";
    public static final String ENDPOINT_BOOKING = "/booking";

    // ── Gatling request labels ────────────────────────────────────────────────
    // These labels appear as row headings in the Gatling HTML report and the
    // consolidated report. Change them here to rename them everywhere at once.

    public static final String REQUEST_AUTHENTICATE     = "Authenticate";
    public static final String REQUEST_GET_ALL_BOOKINGS = "Get all booking ids";
    public static final String REQUEST_CREATE_BOOKING   = "Create new booking";
    public static final String REQUEST_GET_BOOKING      = "Get newly created booking by id";
    public static final String REQUEST_DELETE_BOOKING   = "Delete booking by id";

    // ── Gatling session variable keys ─────────────────────────────────────────
    // Keys written to the Gatling session by one chain and read by another.
    // Using constants prevents silent breakage from a typo in a string literal.

    public static final String SESSION_AUTH_TOKEN = "authToken";
    public static final String SESSION_BOOKING_ID = "newbookingid";

    // ── Test data paths ───────────────────────────────────────────────────────

    public static final String FEEDER_CREATE_BOOKING = "testdata/booking/createNewBooking.json";
    public static final String TEMPLATE_NEW_BOOKING  = "testdata/booking/newBookingTemplate.json";

    // ── Token management ──────────────────────────────────────────────────────

    /** Maximum age of a stored auth token before it is considered expired. */
    public static final long TOKEN_EXPIRY_MS = 3_600_000L; // 1 hour
}