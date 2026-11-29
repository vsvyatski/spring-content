package it.internal.org.springframework.content.rest.controllers.support;

/**
 * Marker subclass of {@link ContentTests} for integration tests that use {@code /contentApi} store paths; the enclosing
 * IT or nested group must declare {@link internal.org.springframework.content.rest.support.BaseUriSliceConfig}.
 *
 * @author Vladimir Svyatski
 */
public class BaseUriContentTests extends ContentTests {
}
