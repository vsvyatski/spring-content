package it.internal.org.springframework.content.rest.controllers.support;

import org.springframework.test.context.NestedTestConfiguration;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * JUnit nested tests inherit the enclosing class {@code @ContextConfiguration} (JUnit 5.8+ default is
 * {@link NestedTestConfiguration.EnclosingConfiguration#OVERRIDE}).
 *
 * @author Vladimir Svyatski
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@NestedTestConfiguration(NestedTestConfiguration.EnclosingConfiguration.INHERIT)
public @interface RestControllerIntegrationTest {
}