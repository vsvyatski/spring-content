package internal.org.springframework.content.mongo.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.*;
import org.springframework.content.mongo.config.EnableMongoStores;
import org.springframework.content.mongo.config.MongoStoreConverter;
import org.springframework.content.test.support.TestSupportPackages;
import org.springframework.content.test.support.mongo.SingleContentMongoStore;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.convert.ConversionService;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class EnableMongoStoresTest {

    private AnnotationConfigApplicationContext context;

    @Configuration
    @EnableMongoStores(basePackages = "contains.no.mongo.repositories")
    @Import(InfrastructureConfig.class)
    public static class EmptyConfig {
    }

    @Configuration
    @EnableMongoStores(basePackages = TestSupportPackages.MONGO)
    @Import(InfrastructureConfig.class)
    public static class TestConfig {
    }

    @Configuration
    @EnableMongoStores(basePackageClasses = SingleContentMongoStore.class)
    @Import(InfrastructureConfig.class)
    public static class BasePackageClassesConfig {
    }

    @Configuration
    @EnableMongoStores(basePackages = TestSupportPackages.MONGO)
    @Import(InfrastructureConfig.class)
    public static class ConverterConfig {
        @Bean
        public MongoStoreConverter<UUID, String> uuidConverter() {
            // Not a lambda: PlacementServiceImpl resolves Converter<S,T> from converter.getClass().
            //noinspection Convert2Lambda
            return new MongoStoreConverter<>() {
                @Override
                public String convert(@NonNull UUID source) {
                    return String.format("/%s", source.toString().replace("-", "/"));
                }
            };
        }
    }

    @Configuration
    public static class InfrastructureConfig extends AbstractMongoClientConfiguration {

        @Override
        protected @NonNull String getDatabaseName() {
            return "spring-content";
        }

        @Bean
        public @NonNull MongoClient mongoClient() {
            return MongoClients.create("mongodb://localhost:27017");
        }

        @Bean
        public GridFsTemplate gridFsTemplate(MappingMongoConverter mongoConverter) {
            return new GridFsTemplate(mongoDbFactory(), mongoConverter);
        }

        @Bean
        public @NonNull MongoDatabaseFactory mongoDbFactory() {
            return new SimpleMongoClientDatabaseFactory(mongoClient(), getDatabaseName());
        }
    }

    @Nested
    class EnableMongoStoresCases {
        @Nested
        @DisplayName("Given an enabled configuration with a Mongo content store bean")
        class EnabledConfigurationWithMongoContentStoreBean {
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
            void shouldHaveMongoContentStoreBean() {
                assertThat(context.getBean(SingleContentMongoStore.class)).isNotNull();
            }

            @Test
            void shouldHaveMongoStoreConverter() {
                assertThat(context.getBean("mongoStorePlacementService")).isNotNull();
            }
        }

        @Nested
        @DisplayName("Given a context with a custom converter")
        class ContextWithCustomConverter {
            @BeforeEach
            void setUp() {
                context = new AnnotationConfigApplicationContext();
                context.register(ConverterConfig.class);
                context.refresh();
            }

            @AfterEach
            void tearDown() {
                context.close();
            }

            @Test
            void shouldUseThatConverter() {
                ConversionService converters = (ConversionService) context
                    .getBean("mongoStorePlacementService");
                assertThat(converters.convert(
                    UUID.fromString(
                        "e49d5464-26ce-11e7-93ae-92361f002671"),
                    String.class)).isEqualTo("/e49d5464/26ce/11e7/93ae/92361f002671");
            }
        }

        @Nested
        @DisplayName("Given an enabled configuration with no Mongo content store beans")
        class EnabledConfigurationWithNoMongoContentStoreBeans {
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
            void shouldLoadContextButHaveNoMongoRepositoryBeans() {
                assertThat(context.getBeanNamesForType(SingleContentMongoStore.class)).isEmpty();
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
                assertThat(context.getBean(SingleContentMongoStore.class)).isNotNull();
            }
        }
    }

    @Nested
    @DisplayName("EnableMongoStores annotation attributes")
    class EnableMongoStoresAnnotation {
        @Test
        void shouldExposeBasePackageClassesAndStoreFactoryBeanClass() {
            EnableMongoStores byClass =
                BasePackageClassesConfig.class.getAnnotation(EnableMongoStores.class);
            assertThat(byClass.basePackageClasses()).containsExactly(SingleContentMongoStore.class);
            assertThat(byClass.storeFactoryBeanClass()).isEqualTo(MongoStoreFactoryBean.class);

            EnableMongoStores byPackage = TestConfig.class.getAnnotation(EnableMongoStores.class);
            assertThat(byPackage.basePackageClasses()).isEmpty();
            assertThat(byPackage.storeFactoryBeanClass()).isEqualTo(MongoStoreFactoryBean.class);
        }
    }
}
