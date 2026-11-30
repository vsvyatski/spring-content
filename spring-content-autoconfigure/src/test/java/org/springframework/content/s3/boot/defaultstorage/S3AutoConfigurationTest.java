package org.springframework.content.s3.boot.defaultstorage;

import internal.org.springframework.content.elasticsearch.boot.autoconfigure.ElasticsearchAutoConfiguration;
import internal.org.springframework.content.s3.boot.autoconfigure.S3ContentAutoConfiguration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.content.s3.config.EnableS3Stores;
import software.amazon.awssdk.services.s3.S3Client;

public class S3AutoConfigurationTest {

    private static final String AWS_REGION_PROPERTY = "aws.region";

    private ApplicationContextRunner contextRunner;

    private static void useAwsRegion() {
        System.setProperty(AWS_REGION_PROPERTY, "us-west-1");
    }

    private static void clearAwsRegion() {
        System.clearProperty(AWS_REGION_PROPERTY);
    }

    @SpringBootApplication(exclude = {ElasticsearchAutoConfiguration.class})
    @EnableS3Stores(basePackageClasses = S3AutoConfigurationTest.class)
    public static class TestConfigWithoutBeans {
        // will be supplied by autoconfiguration
    }

    @Nested
    class S3AutoConfigurationWithDefaultStorage {
        @Nested
        @DisplayName("Given a default storage type of S3")
        class DefaultStorageTypeOfS3 {
            @BeforeEach
            void setUp() {
                useAwsRegion();
                contextRunner = new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(S3ContentAutoConfiguration.class));

                System.setProperty("spring.content.storage.type.default", "s3");
            }

            @AfterEach
            void tearDown() {
                clearAwsRegion();
                System.clearProperty("spring.content.storage.type.default");
            }

            @Test
            void shouldCreateS3ClientBean() {
                contextRunner.withUserConfiguration(TestConfigWithoutBeans.class)
                    .run((context) -> Assertions.assertThat(context).hasSingleBean(S3Client.class));
            }
        }

        @Nested
        @DisplayName("Given a default storage type other than S3")
        class DefaultStorageTypeOtherThanS3 {
            @BeforeEach
            void setUp() {
                contextRunner = new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(S3ContentAutoConfiguration.class));

                System.setProperty("spring.content.storage.type.default", "fs");
            }

            @AfterEach
            void tearDown() {
                System.clearProperty("spring.content.storage.type.default");
            }

            @Test
            void shouldNotCreateS3ClientBean() {
                contextRunner.withUserConfiguration(TestConfigWithoutBeans.class).run((context) -> Assertions.assertThat(context).doesNotHaveBean(S3Client.class));
            }
        }

        @Nested
        @DisplayName("Given no default storage type")
        class NoDefaultStorageType {
            @BeforeEach
            void setUp() {
                useAwsRegion();
                contextRunner = new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(S3ContentAutoConfiguration.class));
            }

            @AfterEach
            void tearDown() {
                clearAwsRegion();
            }

            @Test
            void shouldCreateS3ClientBean() {
                contextRunner.withUserConfiguration(TestConfigWithoutBeans.class)
                    .run((context) -> Assertions.assertThat(context).hasSingleBean(S3Client.class));
            }
        }
    }
}
