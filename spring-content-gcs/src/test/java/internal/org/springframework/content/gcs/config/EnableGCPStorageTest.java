package internal.org.springframework.content.gcs.config;

import com.google.cloud.storage.Storage;
import internal.org.springframework.content.gcs.it.GCSStorageContainer;
import org.junit.jupiter.api.*;
import org.springframework.content.gcs.config.EnableGCPStorage;
import org.springframework.content.gcs.config.GCPStorageConfigurer;
import org.springframework.content.test.support.TestSupportPackages;
import org.springframework.content.test.support.gcs.SingleContentGcsStore;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class EnableGCPStorageTest {

    private GCPStorageConfigurer configurer;
    private AnnotationConfigApplicationContext context;

    @Configuration
    @EnableGCPStorage(basePackages = "contains.no.gcs.repositories")
    @Import(InfrastructureConfig.class)
    public static class EmptyConfig {
    }

    @Configuration
    @EnableGCPStorage(basePackages = TestSupportPackages.GCS)
    @Import(InfrastructureConfig.class)
    public static class TestConfig {
    }

    @Configuration
    @EnableGCPStorage(basePackageClasses = SingleContentGcsStore.class)
    @Import(InfrastructureConfig.class)
    public static class BasePackageClassesConfig {
    }

    @Configuration
    @EnableGCPStorage(basePackages = TestSupportPackages.GCS)
    @Import(InfrastructureConfig.class)
    public static class ConverterConfig {
        @Bean
        public GCPStorageConfigurer configurer() {
            return mock(GCPStorageConfigurer.class);
        }
    }

    @Configuration
    public static class InfrastructureConfig {

        @Bean
        public static Storage storage() {
            return GCSStorageContainer.getStorage();
        }
    }

    @Nested
    class EnableGCPStorageCases {
        @Nested
        @DisplayName("Given a context and a configuration with a GCS content store")
        class ContextAndConfigurationWithGCSContentStore {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                context.register(TestConfig.class);
                context.refresh();
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldHaveContentStoreBean() {
                assertThat(context.getBean(SingleContentGcsStore.class)).isNotNull();
            }

            @Test
            void shouldHavePlacementService() {
                assertThat(context.getBean("gcpStoragePlacementService")).isNotNull();
            }
        }

        @Nested
        @DisplayName("Given a context with a configurer")
        class ContextWithConfigurer {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                context.register(ConverterConfig.class);
                context.refresh();
                configurer = context.getBean(GCPStorageConfigurer.class);
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldCallThatConfigurerToHelpSetupStore() {
                verify(configurer).configureGCPStorageConverters(any());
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
            void shouldNotContainsAnyGcsStoreBeans() {
                assertThat(context.getBeanNamesForType(SingleContentGcsStore.class)).isEmpty();
            }
        }

        @Nested
        @DisplayName("Given basePackageClasses on the annotation")
        class BasePackageClassesScan {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                context.register(BasePackageClassesConfig.class);
                context.refresh();
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldHaveContentStoreBean() {
                assertThat(context.getBean(SingleContentGcsStore.class)).isNotNull();
            }
        }
    }

    @Nested
    @DisplayName("EnableGCPStorage annotation attributes")
    class EnableGCPStorageAnnotation {
        @Test
        void shouldExposeBasePackageClassesAndStoreFactoryBeanClass() {
            EnableGCPStorage byClass = BasePackageClassesConfig.class.getAnnotation(EnableGCPStorage.class);
            assertThat(byClass.basePackageClasses()).containsExactly(SingleContentGcsStore.class);
            assertThat(byClass.storeFactoryBeanClass()).isEqualTo(GCPStorageFactoryBean.class);

            EnableGCPStorage byPackage = TestConfig.class.getAnnotation(EnableGCPStorage.class);
            assertThat(byPackage.basePackageClasses()).isEmpty();
            assertThat(byPackage.storeFactoryBeanClass()).isEqualTo(GCPStorageFactoryBean.class);
        }
    }
}

