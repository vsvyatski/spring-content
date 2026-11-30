package org.springframework.content.fs.boot.autoconfigure;

import internal.org.springframework.content.fs.boot.autoconfigure.FileSystemContentAutoConfiguration;
import internal.org.springframework.content.mongo.boot.autoconfigure.MongoContentAutoConfiguration;
import internal.org.springframework.content.s3.boot.autoconfigure.S3ContentAutoConfiguration;
import internal.org.springframework.content.solr.boot.autoconfigure.SolrAutoConfiguration;
import internal.org.springframework.content.solr.boot.autoconfigure.SolrExtensionAutoConfiguration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.content.fs.config.EnableFileSystemStores;
import org.springframework.content.fs.io.FileSystemResourceLoader;
import org.springframework.content.fs.store.FileSystemContentStore;
import org.springframework.content.test.support.jpa.SingleContentJpaLongIdEntity;
import org.springframework.context.annotation.Bean;

public class ContentFileSystemAutoConfigurationTest {

    private ApplicationContextRunner contextRunner;

    public interface TestEntityContentStore extends FileSystemContentStore<SingleContentJpaLongIdEntity, String> {
    }

    @SpringBootApplication(exclude = {
        SolrAutoConfiguration.class, SolrExtensionAutoConfiguration.class, S3ContentAutoConfiguration.class,
        MongoContentAutoConfiguration.class
    })
    public static class TestConfig {
    }

    @SpringBootApplication(exclude = {
        SolrAutoConfiguration.class, SolrExtensionAutoConfiguration.class, S3ContentAutoConfiguration.class,
        MongoContentAutoConfiguration.class
    })
    public static class ConfigWithLoaderBean {

        @Bean
        FileSystemResourceLoader contributedFileSystemResourceLoader() {
            return new FileSystemResourceLoader("/some/random/path/");
        }
    }

    @SpringBootApplication(exclude = {
        SolrAutoConfiguration.class, SolrExtensionAutoConfiguration.class, S3ContentAutoConfiguration.class,
        MongoContentAutoConfiguration.class
    })
    @EnableFileSystemStores
    public static class ConfigWithExplicitEnableFileSystemStores {
    }

    private static void useFilesystemDefaultStorage() {
        System.setProperty("spring.content.storage.type.default", "fs");
    }

    private static void clearDefaultStorageProperty() {
        System.clearProperty("spring.content.storage.type.default");
    }

    @Nested
    @DisplayName("Given a default configuration")
    class DefaultConfiguration {
        @BeforeEach
        void setUp() {
            useFilesystemDefaultStorage();
            contextRunner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FileSystemContentAutoConfiguration.class));
        }

        @AfterEach
        void tearDown() {
            clearDefaultStorageProperty();
        }

        @Test
        void shouldLoadContext() {
            contextRunner.withUserConfiguration(TestConfig.class).run((context) -> Assertions.assertThat(context).hasSingleBean(TestEntityContentStore.class));
        }
    }

    @Nested
    @DisplayName("Given an environment specifying a filesystem root using Spring prefix")
    class EnvironmentSpecifyingFilesystemRootUsingSpringPrefix {
        @BeforeEach
        void setUp() {
            useFilesystemDefaultStorage();
            contextRunner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FileSystemContentAutoConfiguration.class));
            System.setProperty("spring.content.fs.filesystem-root", "${java.io.tmpdir}/UPPERCASE/NOTATION/");
        }

        @AfterEach
        void tearDown() {
            clearDefaultStorageProperty();
            System.clearProperty("spring.content.fs.filesystem-root");
        }

        @Test
        void shouldHaveFilesystemPropertiesBeanWithCorrectRootSet() {
            contextRunner.withUserConfiguration(TestConfig.class).run((context) -> {
                Assertions.assertThat(context).hasSingleBean(FileSystemContentAutoConfiguration.FileSystemProperties.class);
                Assertions.assertThat(context).getBean(FileSystemContentAutoConfiguration.FileSystemProperties.class).extracting("fileSystemRoot").matches((val) -> val.toString().endsWith("/UPPERCASE/NOTATION/"));
            });
        }
    }

    @Nested
    @DisplayName("Given a configuration that contributes a loader bean")
    class ConfigurationThatContributesLoaderBean {
        @BeforeEach
        void setUp() {
            useFilesystemDefaultStorage();
            contextRunner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FileSystemContentAutoConfiguration.class));
        }

        @AfterEach
        void tearDown() {
            clearDefaultStorageProperty();
        }

        @Test
        @DisabledOnOs(OS.WINDOWS)
        void shouldHaveThatLoaderBeanInContext() {
            contextRunner.withUserConfiguration(ConfigWithLoaderBean.class).run((context) -> {
                Assertions.assertThat(context).hasSingleBean(FileSystemResourceLoader.class);
                Assertions.assertThat(context).getBean(FileSystemResourceLoader.class).extracting("root").matches((val) -> val.toString().contains("/some/random/path"));
            });
        }

        @Test
        @EnabledOnOs(OS.WINDOWS)
        void shouldHaveThatLoaderBeanInContextOnWindows() {
            contextRunner.withUserConfiguration(ConfigWithLoaderBean.class).run((context) -> {
                Assertions.assertThat(context).hasSingleBean(FileSystemResourceLoader.class);
                Assertions.assertThat(context).getBean(FileSystemResourceLoader.class).extracting("root").matches((val) -> val.toString().matches("(?s).*([A-Za-z]:)?\\\\some\\\\random\\\\path.*"));
            });
        }
    }

    @Nested
    @DisplayName("Given a configuration with explicit @EnableFileSystemStores")
    class ConfigurationWithExplicitEnableFileSystemStoresAnnotation {
        @BeforeEach
        void setUp() {
            useFilesystemDefaultStorage();
            contextRunner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FileSystemContentAutoConfiguration.class));
        }

        @AfterEach
        void tearDown() {
            clearDefaultStorageProperty();
        }

        @Test
        void shouldLoadContext() {
            contextRunner.withUserConfiguration(ConfigWithExplicitEnableFileSystemStores.class).run((context) -> {
                Assertions.assertThat(context).hasSingleBean(TestEntityContentStore.class);
                Assertions.assertThat(context).hasSingleBean(FileSystemResourceLoader.class);
            });
        }
    }
}
