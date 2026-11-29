package it.internal.org.springframework.content.rest.controllers.support;

import org.springframework.test.context.TestPropertySource;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Standard {@link org.springframework.test.context.TestPropertySource} for controller IT slices (pairs with
 * {@link RestControllerItPaths}).
 *
 * @author Vladimir Svyatski
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@TestPropertySource(properties = {
    RestControllerItPaths.CONTENT_BASE_URI,
    RestControllerItPaths.DATA_REST_BASE_PATH
})
public @interface RestControllerItPropertySource {
}
