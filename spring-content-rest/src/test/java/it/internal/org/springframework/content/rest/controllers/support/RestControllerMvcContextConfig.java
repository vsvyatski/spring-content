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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Context configuration inherited by nested tests in shared controller scenario classes (for example
 * {@link VersionTests}) without making those classes standalone Spring tests.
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
