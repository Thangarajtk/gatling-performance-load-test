package config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.ConfigFactory;

/**
 * OWNER interface mapping for application.properties keys used across simulations.
 * Provides both typed configuration access and generic property lookup.
 */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:env",
        "system:properties",
        "classpath:application.properties"})
public interface ConfigProperties extends Config {

    ConfigProperties CONFIG_PROPERTIES = ConfigFactory.create(ConfigProperties.class);

    // Booking API
    @Key("booking.api.base.url")
    String bookingApiBaseUrl();

    @Key("booking.api.content.type.header")
    @DefaultValue("application/json")
    String bookingApiContentTypeHeader();

    @Key("booking.api.accept.header")
    @DefaultValue("application/json")
    String bookingApiAcceptHeader();

    @Key("booking.api.users")
    @DefaultValue("1")
    int bookingApiUsers();

    @Key("booking.api.ramp.duration.seconds")
    @DefaultValue("10")
    int bookingApiRampDurationSeconds();

    @Key("booking.api.test.duration.seconds")
    @DefaultValue("60")
    int bookingApiTestDurationSeconds();

    @Key("booking.api.think.time.seconds")
    @DefaultValue("1")
    int bookingApiThinkTimeSeconds();

    @Key("booking.api.auth.username")
    @DefaultValue("")
    String bookingApiAuthUsername();

    @Key("booking.api.auth.password")
    @DefaultValue("")
    String bookingApiAuthPassword();
}
