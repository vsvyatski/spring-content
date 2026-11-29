package internal.org.springframework.content.rest.support;

import org.springframework.content.rest.config.ContentRestConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FullyQualifiedLinksSliceConfig {

    @Bean
    public ContentRestConfigurer contentRestConfigurer() {
        return config -> config.setFullyQualifiedLinks(true);
    }
}
