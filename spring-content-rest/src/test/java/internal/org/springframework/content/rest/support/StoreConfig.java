package internal.org.springframework.content.rest.support;

import internal.org.springframework.content.rest.support.config.JpaInfrastructureConfig;
import org.springframework.content.fs.config.EnableFileSystemStores;
import org.springframework.content.fs.io.FileSystemResourceLoader;
import org.springframework.content.rest.config.ContentRestConfigurer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.util.StringUtils;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.io.File;
import java.net.URI;

@Configuration
@Import(TestRenditionConfig.class)
@EnableJpaRepositories(basePackages = "internal.org.springframework.content.rest.support")
@EnableTransactionManagement
@EnableFileSystemStores(basePackages = "internal.org.springframework.content.rest.support")
@Profile("store")
public class StoreConfig extends JpaInfrastructureConfig {

    @Bean
    RepositoryRestConfigurer repositoryRestConfigurer(
        @Value("${spring.data.rest.it.base-path:}") String dataRestBasePath) {

        return RepositoryRestConfigurer.withConfig((config, corsRegistry) -> {

            corsRegistry.addMapping("/**") //
                .allowedMethods("GET", "PUT", "POST") //
                .allowedOrigins("http://far.far.away", "http://www.someurl.com");

            if (StringUtils.hasText(dataRestBasePath)) {
                config.setBasePath(dataRestBasePath);
            }

            config.withEntityLookup().forRepository(NaturalIdContentEntityRepository.class, NaturalIdContentEntity::getName, NaturalIdContentEntityRepository::findByName);
        });
    }

    @Bean
    ContentRestConfigurer contentRestConfigurer(
        @Value("${spring.content.rest.it.base-uri:}") String contentBaseUri) {
        return config -> {
            config.getCorsRegistry().addMapping("/**") //
                .allowedMethods("GET", "PUT", "POST") //
                .allowedOrigins("http://far.far.away", "http://www.someurl.com");
            if (StringUtils.hasText(contentBaseUri)) {
                config.setBaseUri(URI.create(contentBaseUri));
            }
        };
    }

    @Bean
    FileSystemResourceLoader fileSystemResourceLoader() {
        return new FileSystemResourceLoader(filesystemRoot().getAbsolutePath());
    }

    @Bean
    public File filesystemRoot() {
        File baseDir = new File(System.getProperty("java.io.tmpdir"));
        File filesystemRoot = new File(baseDir, "spring-content-controller-tests");
        if (!filesystemRoot.mkdirs() && !filesystemRoot.isDirectory()) {
            throw new IllegalStateException("Failed to create " + filesystemRoot);
        }
        return filesystemRoot;
    }
}
