package it.rest.embedded.id;

import internal.org.springframework.content.rest.it.SecurityConfiguration;
import internal.org.springframework.content.rest.it.boot.RestIntegrationBootApplication;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.springframework.boot.SpringApplication;
import org.springframework.content.fs.config.EnableFileSystemStores;
import org.springframework.content.fs.io.FileSystemResourceLoader;
import org.springframework.content.jpa.config.EnableJpaStores;
import org.springframework.content.rest.config.ContentRestConfigurer;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.data.rest.webmvc.spi.BackendIdConverter;
import org.springframework.format.FormatterRegistry;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;

@RestIntegrationBootApplication
@Import({
    RestConfiguration.class, SecurityConfiguration.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, EmbeddedIdInfrastructureConfig.class
})
@EnableJpaRepositories(considerNestedRepositories = true, basePackages = "it.rest.embedded.id")
@EnableFileSystemStores(basePackages = "it.rest.embedded.id")
@EnableJpaStores(basePackages = "it.rest.embedded.id")
@EnableTransactionManagement
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    FileSystemResourceLoader filesystemRoot() throws IOException {
        return new FileSystemResourceLoader(Files.createTempDirectory("").toFile().getAbsolutePath());
    }

    @Bean
    @NullMarked
    BackendIdConverter embeddedIdBackendIdConverter() {
        return new BackendIdConverter() {
            @Override
            public Serializable fromRequestId(String id, Class<?> entityType) {
                return StringToTestEntityIdConverter.INSTANCE.convert(id);
            }

            @Override
            public String toRequestId(Serializable id, Class<?> entityType) {
                return id.toString();
            }

            @Override
            public boolean supports(Class<?> entityType) {
                return EmbeddedIdTest.TestEntity.class.isAssignableFrom(entityType);
            }
        };
    }

    @Bean
    WebMvcConfigurer embeddedIdConversion() {
        return new WebMvcConfigurer() {
            @Override
            public void addFormatters(@NonNull FormatterRegistry registry) {
                registry.addConverter(StringToTestEntityIdConverter.INSTANCE);
            }
        };
    }

    @Bean
    ContentRestConfigurer configureConversionService() {
        return config -> config.converters().addConverter(StringToTestEntityIdConverter.INSTANCE);
    }
}
