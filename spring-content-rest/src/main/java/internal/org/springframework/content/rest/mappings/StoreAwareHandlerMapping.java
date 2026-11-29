package internal.org.springframework.content.rest.mappings;

import internal.org.springframework.content.rest.annotations.StoreAwareController;
import org.jspecify.annotations.NonNull;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.condition.PathPatternsRequestCondition;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.net.URI;

import static java.lang.String.format;

public class StoreAwareHandlerMapping extends RequestMappingHandlerMapping {

    private final RestConfiguration configuration;

    public StoreAwareHandlerMapping(RestConfiguration configuration) {
        Assert.notNull(configuration, "RestConfiguration must not be null!");
        this.configuration = configuration;
    }

    public RestConfiguration getConfiguration() {
        return configuration;
    }

    @Override
    protected RequestMappingInfo getMappingForMethod(@NonNull Method method, @NonNull Class<?> handlerType) {
        RequestMappingInfo info = super.getMappingForMethod(method, handlerType);
        if (info == null) {
            return null;
        }
        String prefix = configuration.getBaseUri().toString();
        if (!StringUtils.hasText(prefix)) {
            return info;
        }
        PathPatternsRequestCondition pathPatterns = info.getPathPatternsCondition();
        if (pathPatterns == null) {
            return info;
        }
        String[] augmentedPatterns = pathPatterns.getPatternValues().stream()
            .map(prefix::concat).toArray(String[]::new);
        return info.mutate().paths(augmentedPatterns).build();
    }

    @Override
    protected boolean isHandler(@NonNull Class<?> beanType) {
        Class<?> type = ClassUtils.getUserClass(beanType);

        return type.isAnnotationPresent(StoreAwareController.class);
    }

    @Override
    public void afterPropertiesSet() {
        configuration.ensureContentRestConfigured();
        URI baseUri = configuration.getBaseUri();
        if (baseUri.isAbsolute()) {
            throw new UnsupportedOperationException(format("absolute base URIs not supported %s", baseUri));
        }

        super.afterPropertiesSet();
    }
}
