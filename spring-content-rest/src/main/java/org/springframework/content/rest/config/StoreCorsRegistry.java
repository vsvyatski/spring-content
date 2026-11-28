package org.springframework.content.rest.config;

import org.jspecify.annotations.NullMarked;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;

@NullMarked
public class StoreCorsRegistry extends CorsRegistry {

    @Override
    public Map<String, CorsConfiguration> getCorsConfigurations() {
        return super.getCorsConfigurations();
    }
}
