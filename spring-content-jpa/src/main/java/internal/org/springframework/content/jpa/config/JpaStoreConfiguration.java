package internal.org.springframework.content.jpa.config;

import internal.org.springframework.content.jpa.io.*;
import org.springframework.content.jpa.io.BlobResourceLoader;
import org.springframework.content.jpa.io.CustomizableBlobResourceLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.List;

@Configuration
public class JpaStoreConfiguration {

    @Bean
    public DelegatingBlobResourceLoader blobResourceLoader(DataSource ds, List<BlobResourceLoader> loaders) {
        return new DelegatingBlobResourceLoader(ds, loaders);
    }

    @Bean
    public BlobResourceLoader genericBlobResourceLoader(DataSource ds, PlatformTransactionManager txnMgr) {
        return new CustomizableBlobResourceLoader(new JdbcTemplate(ds), txnMgr, "GENERIC", GenericBlobResource::new);
    }

    @Bean
    public BlobResourceLoader mariaDbBlobResourceLoader(DataSource ds, PlatformTransactionManager txnMgr) {
        return new CustomizableBlobResourceLoader(new JdbcTemplate(ds), txnMgr, "MariaDB", MariaDbBlobResource::new);
    }

    @Bean
    public BlobResourceLoader postgresBlobResourceLoader(DataSource ds, PlatformTransactionManager txnMgr) {
        return new CustomizableBlobResourceLoader(
            new JdbcTemplate(ds), txnMgr, "PostgreSQL", PostgresBlobResource::new);
    }

    @Bean
    public BlobResourceLoader sqlServerBlobResourceLoader(DataSource ds, PlatformTransactionManager txnMgr) {
        return new CustomizableBlobResourceLoader(
            new JdbcTemplate(ds), txnMgr, "Microsoft SQL Server", SQLServerBlobResource::new);
    }
}
