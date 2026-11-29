package it.internal.org.springframework.content.rest.controllers.support;

import internal.org.springframework.content.rest.support.EntityConfig;
import internal.org.springframework.content.rest.support.EventListenerConfig;
import internal.org.springframework.content.rest.support.StoreConfig;
import org.springframework.content.rest.config.HypermediaConfiguration;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.NestedTestConfiguration;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

import java.lang.annotation.*;

/**
 * Controller harness MVC slice. {@link StoreConfig} defaults to {@link RestControllerItPaths#CONTENT_API} and
 * {@link RestControllerItPaths#DATA_REST}. Marker subclasses such as {@link BaseUriContentTests} name path layout only.
 * {@link Transactional} applies to nested JUnit test classes that inherit this harness (outer {@code *IT}
 * {@link Transactional} does not).
 *
 * @author Vladimir Svyatski
 */
@Transactional
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@WebAppConfiguration
@ActiveProfiles("store")
@ContextConfiguration(classes = {
    StoreConfig.class, EntityConfig.class, EventListenerConfig.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, RestConfiguration.class, HypermediaConfiguration.class
})
@NestedTestConfiguration(NestedTestConfiguration.EnclosingConfiguration.INHERIT)
@RestControllerItPropertySource
public @interface RestControllerMvcContextConfig {
}
