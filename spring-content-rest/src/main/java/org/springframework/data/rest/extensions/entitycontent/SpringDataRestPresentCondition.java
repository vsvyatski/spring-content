package org.springframework.data.rest.extensions.entitycontent;

import org.jspecify.annotations.NullMarked;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.ClassUtils;

@NullMarked
public class SpringDataRestPresentCondition implements Condition {

    private static final String REPOSITORY_REST_CONFIGURER =
        "org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer";

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return ClassUtils.isPresent(REPOSITORY_REST_CONFIGURER, context.getClassLoader());
    }
}
