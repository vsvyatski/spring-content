package it.rest.embedded.id;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.content.test.support.EmbeddedJpa;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * In-memory JPA for {@link EmbeddedIdTest}.
 *
 * @author Vladimir Svyatski
 */
@Configuration
public class EmbeddedIdInfrastructureConfig {

    @Bean
    DataSource dataSource() {
        return EmbeddedJpa.embeddedDataSource(EmbeddedDatabaseType.H2);
    }

    @Bean
    LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean factory =
            EmbeddedJpa.entityManagerFactory(dataSource(), Database.H2, "it.rest.embedded.id");
        factory.setPersistenceUnitName("embedded-id-it");
        factory.afterPropertiesSet();
        return factory;
    }

    @Bean
    PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return EmbeddedJpa.transactionManager(entityManagerFactory);
    }
}
