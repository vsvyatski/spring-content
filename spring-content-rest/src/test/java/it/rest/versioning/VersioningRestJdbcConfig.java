package it.rest.versioning;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.content.test.support.EmbeddedJpa;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.versions.test.support.VersioningTestPackages;

import javax.sql.DataSource;
import java.util.Objects;

/**
 * H2 JPA infrastructure for {@link LockingAndVersioningRestIT}.
 *
 * @author Vladimir Svyatski
 */
@Configuration
public class VersioningRestJdbcConfig {

    @Value("/org/springframework/versions/jpa/schema-drop-h2.sql")
    private ClassPathResource dropVersionSchema;
    @Value("/org/springframework/versions/jpa/schema-h2.sql")
    private ClassPathResource createVersionSchema;

    @Bean
    public DataSource dataSource() {
        return EmbeddedJpa.embeddedDataSource(EmbeddedDatabaseType.H2);
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        return EmbeddedJpa.entityManagerFactory(
            dataSource(), Database.H2, "it.rest.versioning", VersioningTestPackages.JPA);
    }

    @Bean
    @DependsOn("entityManagerFactory")
    public PlatformTransactionManager transactionManager(
        @Autowired LocalContainerEntityManagerFactoryBean entityManagerFactory) {
        return EmbeddedJpa.transactionManager(Objects.requireNonNull(entityManagerFactory.getObject()));
    }

    @Bean
    public DataSourceInitializer versioningSchemaInitializer(DataSource dataSource) {
        return EmbeddedJpa.schemaInitializer(dataSource, dropVersionSchema, createVersionSchema);
    }
}
