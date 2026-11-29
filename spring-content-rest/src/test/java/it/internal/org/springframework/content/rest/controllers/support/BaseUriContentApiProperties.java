package it.internal.org.springframework.content.rest.controllers.support;

/**
 * {@link org.springframework.test.context.TestPropertySource} entries for {@code /contentApi} controller IT scenarios.
 *
 * @author Vladimir Svyatski
 */
public final class BaseUriContentApiProperties {

    public static final String CONTENT_BASE_URI = "spring.content.rest.it.base-uri=/contentApi";

    public static final String DATA_REST_BASE_PATH = "spring.data.rest.it.base-path=/api";

    private BaseUriContentApiProperties() {
    }
}
