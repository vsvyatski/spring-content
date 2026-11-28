package org.springframework.content.jpa.io;

import internal.org.springframework.content.jpa.io.GenericBlobResource;
import internal.org.springframework.content.jpa.io.ResourceProvider;
import org.jspecify.annotations.NonNull;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.util.ClassUtils;

public class CustomizableBlobResourceLoader implements BlobResourceLoader {

    private final JdbcTemplate template;
    private final PlatformTransactionManager txnMgr;
    private final String databaseName;
    private final ResourceProvider resourceProvider;

    public CustomizableBlobResourceLoader(JdbcTemplate template, PlatformTransactionManager txnMgr) {
        this.template = template;
        this.txnMgr = txnMgr;
        this.databaseName = "GENERIC";
        this.resourceProvider = GenericBlobResource::new;
    }

    public CustomizableBlobResourceLoader(JdbcTemplate template, PlatformTransactionManager txnMgr, String databaseName, ResourceProvider resourceProvider) {
        this.template = template;
        this.txnMgr = txnMgr;
        this.databaseName = databaseName;
        this.resourceProvider = resourceProvider;
    }

    @Override
    public String getDatabaseName() {
        return databaseName;
    }

    @Override
    public @NonNull Resource getResource(@NonNull String location) {
        return resourceProvider.getResource(location, template, txnMgr);
    }

    @Override
    public ClassLoader getClassLoader() {
        return ClassUtils.getDefaultClassLoader();
    }
}
