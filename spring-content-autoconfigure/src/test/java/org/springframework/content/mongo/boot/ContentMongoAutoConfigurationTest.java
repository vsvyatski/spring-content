package org.springframework.content.mongo.boot;

import com.mongodb.client.MongoClient;
import internal.org.springframework.content.fs.boot.autoconfigure.FileSystemContentAutoConfiguration;
import internal.org.springframework.content.mongo.boot.autoconfigure.MongoContentAutoConfiguration;
import internal.org.springframework.content.s3.boot.autoconfigure.S3ContentAutoConfiguration;
import internal.org.springframework.content.solr.boot.autoconfigure.SolrAutoConfiguration;
import internal.org.springframework.content.solr.boot.autoconfigure.SolrExtensionAutoConfiguration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.content.mongo.store.MongoContentStore;
import org.springframework.content.test.support.mongo.SingleContentMongoDocument;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

import static org.mockito.Mockito.mock;

/**
 * Slice test for {@link MongoContentAutoConfiguration}: store bean registration only. Uses Mockito
 * {@link MongoClient} and {@link GridFsTemplate} beans, not Testcontainers; GridFS wiring is covered in
 * {@code spring-content-mongo}.
 *
 * @author Vladimir Svyatski
 */
public class ContentMongoAutoConfigurationTest {

    private static final String DEFAULT_STORAGE_GRIDFS = "spring.content.storage.type.default=gridfs";

    private ApplicationContextRunner contextRunner;

    public interface TestEntityContentStore extends MongoContentStore<SingleContentMongoDocument, String> {
    }

    @Configuration
    public static class MongoTestInfrastructure {

        @Bean
        MongoClient mongoClient() {
            return mock(MongoClient.class);
        }

        @Bean
        GridFsTemplate gridFsTemplate() {
            return mock(GridFsTemplate.class);
        }
    }

    @SpringBootApplication(exclude = {
        SolrAutoConfiguration.class, SolrExtensionAutoConfiguration.class, S3ContentAutoConfiguration.class,
        FileSystemContentAutoConfiguration.class
    })
    public static class TestConfig {
    }

    @Nested
    @DisplayName("Given GridFS default storage and mock Mongo infrastructure")
    class ContentMongoAutoConfiguration {
        @BeforeEach
        void setUp() {
            contextRunner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(MongoContentAutoConfiguration.class))
                .withUserConfiguration(MongoTestInfrastructure.class)
                .withPropertyValues(DEFAULT_STORAGE_GRIDFS);
        }

        @Test
        @DisplayName("registers a content store when MongoClient and GridFsTemplate beans exist")
        void shouldRegisterContentStoreWhenMongoInfrastructureIsPresent() {
            contextRunner.withUserConfiguration(TestConfig.class)
                .run((context) -> {
                    Assertions.assertThat(context).hasSingleBean(TestEntityContentStore.class);
                    Assertions.assertThat(context).hasSingleBean(MongoClient.class);
                    Assertions.assertThat(context).hasSingleBean(GridFsTemplate.class);
                });
        }
    }
}
