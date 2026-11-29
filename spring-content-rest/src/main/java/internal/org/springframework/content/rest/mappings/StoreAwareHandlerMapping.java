package internal.org.springframework.content.rest.mappings;

import internal.org.springframework.content.rest.annotations.StoreAwareController;
import org.jspecify.annotations.NonNull;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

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
    protected boolean isHandler(@NonNull Class<?> beanType) {
        Class<?> type = ClassUtils.getUserClass(beanType);

        return type.isAnnotationPresent(StoreAwareController.class);
    }

    @Override
    public void afterPropertiesSet() {
        URI baseUri = configuration.getBaseUri();
        if (baseUri.isAbsolute()) {
            throw new UnsupportedOperationException(format("absolute base URIs not supported %s", baseUri));
        }

        super.afterPropertiesSet();
    }
}
