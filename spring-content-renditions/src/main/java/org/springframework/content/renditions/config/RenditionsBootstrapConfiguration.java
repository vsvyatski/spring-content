package org.springframework.content.renditions.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Aggregates renditions configuration for Spring-style bootstrap imports.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
@Configuration
@Import({ RenditionsConfiguration.class, DefaultRenditionsServicesConfiguration.class })
public class RenditionsBootstrapConfiguration {
}