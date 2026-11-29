package it.internal.org.springframework.content.rest.controllers.support;

import internal.org.springframework.content.rest.support.EventListenerConfig;
import internal.org.springframework.content.rest.support.StoreConfig;
import org.springframework.content.rest.config.HypermediaConfiguration;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.NestedTestConfiguration;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

import java.lang.annotation.*;

/**
 * Default harness MVC slice (no {@link internal.org.springframework.content.rest.support.BaseUriSliceConfig}). Scenario
 * types carry this meta-annotation; enclosing ITs add {@code BaseUriSliceConfig} in their own {@link ContextConfiguration}
 * when scenarios target {@code /contentApi}. Do not put {@link RestControllerBaseUriMvcContextConfig} on scenario
 * subclasses inside those ITs — that replaces the IT context and breaks {@code @Autowired} on the outer class.
 *
 * @author Vladimir Svyatski
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@WebAppConfiguration
@ActiveProfiles("store")
@ContextConfiguration(classes = {
    StoreConfig.class, EventListenerConfig.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, RestConfiguration.class, HypermediaConfiguration.class
})
@NestedTestConfiguration(NestedTestConfiguration.EnclosingConfiguration.INHERIT)
public @interface RestControllerMvcContextConfig {
}
