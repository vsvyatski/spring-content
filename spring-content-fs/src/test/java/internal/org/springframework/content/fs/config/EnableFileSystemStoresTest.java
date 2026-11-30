package internal.org.springframework.content.fs.config;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.content.fs.config.EnableFileSystemStores;
import org.springframework.content.fs.config.FileSystemStoreConfigurer;
import org.springframework.content.fs.config.FileSystemStoreConverter;
import org.springframework.content.fs.io.FileSystemResourceLoader;
import org.springframework.content.test.support.TestSupportPackages;
import org.springframework.content.test.support.fs.SingleContentFsStore;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class EnableFileSystemStoresTest {

    private static final String FILE_SYSTEM_ROOT_PROPERTY = "spring.content.fs.file-system-root";

    private FileSystemStoreConfigurer configurer;
    private AnnotationConfigApplicationContext context;

    private static void addTestFilesystemRoot(AnnotationConfigApplicationContext context) {
        String root;
        try {
            root = Files.createTempDirectory("sc-enable-fs-stores-").toAbsolutePath().toString();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create filesystem root for test", e);
        }
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource(
            "enableFileSystemStoresTest", Map.of(FILE_SYSTEM_ROOT_PROPERTY, root)));
    }

    @Configuration
    @EnableFileSystemStores(basePackages = "contains.no.fs.repositories")
    public static class EmptyConfig {
    }

    @Configuration
    @EnableFileSystemStores(basePackages = TestSupportPackages.FS)
    public static class TestConfig {

        @Value("${spring.content.fs.file-system-root}")
        private String filesystemRoot;

        @Bean
        FileSystemResourceLoader fileSystemResourceLoader() {
            return new FileSystemResourceLoader(filesystemRoot);
        }
    }

    @Configuration
    @EnableFileSystemStores(basePackageClasses = SingleContentFsStore.class)
    public static class BasePackageClassesConfig {

        @Value("${spring.content.fs.file-system-root}")
        private String filesystemRoot;

        @Bean
        FileSystemResourceLoader fileSystemResourceLoader() {
            return new FileSystemResourceLoader(filesystemRoot);
        }
    }

    @Configuration
    @EnableFileSystemStores(basePackages = TestSupportPackages.FS)
    public static class ConverterConfig {

        @Value("${spring.content.fs.file-system-root}")
        private String filesystemRoot;

        @Bean
        public FileSystemStoreConverter<UUID, String> uuidConverter() {
            return source -> String.format("/%s", source.toString().replace("-", "/"));
        }

        @Bean
        public FileSystemStoreConfigurer configurer() {
            return mock(FileSystemStoreConfigurer.class);
        }

        @Bean
        FileSystemResourceLoader fileSystemResourceLoader() {
            return new FileSystemResourceLoader(filesystemRoot);
        }
    }

    @Nested
    class EnableFileSystemStoresCases {
        @Nested
        @DisplayName("Given a context and a configuration with a filesystem content store bean")
        class ContextAndConfigurationWithFilesystemContentStoreBean {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                addTestFilesystemRoot(context);
                context.register(TestConfig.class);
                context.refresh();
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldHaveContentStoreBean() {
                assertThat(context.getBean(SingleContentFsStore.class)).isNotNull();
            }

            @Test
            void shouldHaveFilesystemPlacementServiceBean() {
                assertThat(context.getBean("filesystemStorePlacementService")).isNotNull();
            }

            @Test
            void shouldHaveFileSystemResourceLoaderBean() {
                assertThat(context.getBean("fileSystemResourceLoader")).isNotNull();
            }
        }

        @Nested
        @DisplayName("Given a context with a configurer")
        class ContextWithConfigurer {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                addTestFilesystemRoot(context);
                context.register(ConverterConfig.class);
                context.refresh();
                configurer = context.getBean(FileSystemStoreConfigurer.class);
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldCallThatConfigurerToHelpCustomizeStore() {
                verify(configurer).configureStorageConverters(any());
            }
        }

        @Nested
        @DisplayName("Given a context with an empty configuration")
        class ContextWithEmptyConfiguration {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                context.register(EmptyConfig.class);
                context.refresh();
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldNotContainAnyFilesystemRepositoryBeans() {
                assertThat(context.getBeanNamesForType(SingleContentFsStore.class)).isEmpty();
            }
        }

        @Nested
        @DisplayName("Given basePackageClasses on the annotation")
        class BasePackageClassesScan {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                addTestFilesystemRoot(context);
                context.register(BasePackageClassesConfig.class);
                context.refresh();
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldHaveContentStoreBean() {
                assertThat(context.getBean(SingleContentFsStore.class)).isNotNull();
            }
        }
    }

    @Nested
    @DisplayName("EnableFileSystemStores annotation attributes")
    class EnableFileSystemStoresAnnotation {
        @Test
        void shouldExposeBasePackageClassesAndStoreFactoryBeanClass() {
            EnableFileSystemStores byClass =
                BasePackageClassesConfig.class.getAnnotation(EnableFileSystemStores.class);
            assertThat(byClass.basePackageClasses()).containsExactly(SingleContentFsStore.class);
            assertThat(byClass.storeFactoryBeanClass()).isEqualTo(FileSystemStoreFactoryBean.class);

            EnableFileSystemStores byPackage = TestConfig.class.getAnnotation(EnableFileSystemStores.class);
            assertThat(byPackage.basePackageClasses()).isEmpty();
            assertThat(byPackage.storeFactoryBeanClass()).isEqualTo(FileSystemStoreFactoryBean.class);
        }
    }
}
