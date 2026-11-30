package org.springframework.content.solr.boot;

import internal.org.springframework.content.elasticsearch.boot.autoconfigure.ElasticsearchAutoConfiguration;
import internal.org.springframework.content.fs.boot.autoconfigure.FileSystemContentAutoConfiguration;
import internal.org.springframework.content.mongo.boot.autoconfigure.MongoContentAutoConfiguration;
import internal.org.springframework.content.s3.boot.autoconfigure.S3ContentAutoConfiguration;
import internal.org.springframework.content.solr.boot.autoconfigure.SolrAutoConfiguration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class SolrAutoConfigurationTest {

    private ApplicationContextRunner contextRunner;

    @SpringBootApplication(exclude = {
        ElasticsearchAutoConfiguration.class, S3ContentAutoConfiguration.class,
        FileSystemContentAutoConfiguration.class, MongoContentAutoConfiguration.class
    })
    public static class TestConfig {
    }

    @Nested
    class Solr {
        @Nested
        @DisplayName("Given an application context with a Solr client bean and Solr auto configuration")
        class ApplicationContextWithSolrClientBeanAndSolrAutoConfiguration {
            @BeforeEach
            void setUp() {
                contextRunner = new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(SolrAutoConfiguration.class));
            }

            @Test
            void shouldIncludeAutoconfiguredSolrIndexerBean() {
                contextRunner.withUserConfiguration(TestConfig.class)
                    .run((context) ->
                        Assertions.assertThat(context).getBean("solrFulltextIndexerEventListener").isNotNull());
            }
        }
    }
}
