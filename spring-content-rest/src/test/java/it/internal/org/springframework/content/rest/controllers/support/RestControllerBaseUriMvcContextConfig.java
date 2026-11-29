package it.internal.org.springframework.content.rest.controllers.support;

import internal.org.springframework.content.rest.support.BaseUriSliceConfig;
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
 * {@link RestControllerMvcContextConfig} plus {@link BaseUriSliceConfig} for harness scenarios that target
 * {@code /contentApi} store paths and {@code /api} Data REST base paths.
 *
 * @author Vladimir Svyatski
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@WebAppConfiguration
@ActiveProfiles("store")
@ContextConfiguration(classes = {
    StoreConfig.class, BaseUriSliceConfig.class, EventListenerConfig.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, RestConfiguration.class, HypermediaConfiguration.class
})
@NestedTestConfiguration(NestedTestConfiguration.EnclosingConfiguration.INHERIT)
public @interface RestControllerBaseUriMvcContextConfig {
}
