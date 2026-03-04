package protocol;

import io.gatling.javaapi.http.HttpProtocolBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static config.ConfigProperties.CONFIG_PROPERTIES;
import static io.gatling.javaapi.http.HttpDsl.http;

/**
 * Factory class for creating HTTP protocol builders.
 * Centralizes HTTP protocol configuration to follow DRY principle.
 * Uses OWNER ConfigProperties for configuration access.
 */
public class HttpProtocolBuilderFactory {

    private static final Logger logger = LoggerFactory.getLogger(HttpProtocolBuilderFactory.class);

    /**
     * Creates HTTP protocol for Booking API
     */
    public static HttpProtocolBuilder bookingApiProtocol() {
        String baseUrl = CONFIG_PROPERTIES.bookingApiBaseUrl();
        String contentType = CONFIG_PROPERTIES.bookingApiContentTypeHeader();
        String acceptHeader = CONFIG_PROPERTIES.bookingApiAcceptHeader();

        logger.info("Configuring Booking API protocol for base URL: {}", baseUrl);

        return http
                .baseUrl(baseUrl)
                .acceptHeader(acceptHeader)
                .contentTypeHeader(contentType)
                .inferHtmlResources();
    }

}

