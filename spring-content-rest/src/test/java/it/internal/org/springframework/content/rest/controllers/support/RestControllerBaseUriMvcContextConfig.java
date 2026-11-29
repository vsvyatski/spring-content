package it.internal.org.springframework.content.rest.controllers.support;

import internal.org.springframework.content.rest.support.EventListenerConfig;
import internal.org.springframework.content.rest.support.StoreConfig;
import org.springframework.content.rest.config.HypermediaConfiguration;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.NestedTestConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

import java.lang.annotation.*;

/**
 * Harness MVC slice for {@code /contentApi} paths ({@link BaseUriContentApiProperties} + {@link StoreConfig}). Prefer
 * {@link BaseUriContentTests} markers or scenario nests in ITs; for direct {@code @ContextConfiguration} slices use
 * {@link internal.org.springframework.content.rest.support.BaseUriSliceConfig}.
 *
 * @author Vladimir Svyatski
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@WebAppConfiguration
@ActiveProfiles("store")
@TestPropertySource(properties = {
    BaseUriContentApiProperties.CONTENT_BASE_URI, BaseUriContentApiProperties.DATA_REST_BASE_PATH
})
@ContextConfiguration(classes = {
    StoreConfig.class, EventListenerConfig.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, RestConfiguration.class, HypermediaConfiguration.class
})
@NestedTestConfiguration(NestedTestConfiguration.EnclosingConfiguration.INHERIT)
public @interface RestControllerBaseUriMvcContextConfig {
}
