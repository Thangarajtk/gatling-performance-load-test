package protocol;

import enums.Components;
import exceptions.LoadTestException;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static config.ConfigProperties.CONFIG_PROPERTIES;
import static io.gatling.javaapi.http.HttpDsl.http;

/**
 * Builds the shared {@link HttpProtocolBuilder} used by all simulations.
 *
 * <p>Centralizes HTTP client configuration so that base URL, content-type, and
 * accept headers are defined in one place and read from {@code application.properties}.
 *
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HttpProtocolBuilderFactory {

    /**
     * Returns an {@link HttpProtocolBuilder} configured for the Booking API.
     *
     * @throws LoadTestException if {@code booking.api.base.url} is not set
     */
    public static HttpProtocolBuilder bookingApiProtocol() {
        String baseUrl      = CONFIG_PROPERTIES.bookingApiBaseUrl();
        String contentType  = CONFIG_PROPERTIES.bookingApiContentTypeHeader();
        String acceptHeader = CONFIG_PROPERTIES.bookingApiAcceptHeader();

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new LoadTestException(
                    "[" + Components.BOOKING_API + "] base URL is not configured. " +
                            "Set 'booking.api.base.url' in application.properties.");
        }

        log.info("[{}] HTTP protocol configured — base URL: {}", Components.BOOKING_API, baseUrl);

        return http
                .baseUrl(baseUrl)
                .acceptHeader(acceptHeader)
                .contentTypeHeader(contentType);
    }
}
