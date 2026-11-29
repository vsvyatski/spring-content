package internal.org.springframework.content.rest.support;

import org.jspecify.annotations.NonNull;
import org.springframework.content.rest.config.ContentRestConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.net.URI;

@Configuration
public class BaseUriSliceConfig {

    @Bean
    public RepositoryRestConfigurer repositoryRestConfigurer() {
        return new RepositoryRestConfigurer() {

            @Override
            public void configureRepositoryRestConfiguration(@NonNull RepositoryRestConfiguration config,
                                                             @NonNull CorsRegistry cors) {
                config.setBasePath("/api");
            }
        };
    }

    @Bean
    public ContentRestConfigurer configurer() {
        return config -> config.setBaseUri(URI.create("/contentApi"));
    }
}
