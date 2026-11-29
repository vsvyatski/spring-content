package internal.org.springframework.content.azure.config;

import com.azure.spring.cloud.core.resource.AzureStorageBlobProtocolResolver;
import com.azure.storage.blob.BlobServiceClient;
import internal.org.springframework.content.azure.store.DefaultAzureStorageImpl;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.Store;
import org.springframework.content.commons.store.factory.AbstractStoreFactoryBean;
import org.springframework.content.commons.utils.PlacementService;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.util.Assert;
import org.springframework.versions.LockingAndVersioningProxyFactory;

import java.io.Serializable;

public class AzureStorageFactoryBean extends AbstractStoreFactoryBean {

    private ApplicationContext context;

    private BlobServiceClient client;

    private PlacementService storePlacementService;

    private AzureStorageBlobProtocolResolver resolver;

    @Autowired(required = false)
    private MappingContext mappingContext;

    @Autowired(required = false)
    private LockingAndVersioningProxyFactory versioning;

    public AzureStorageFactoryBean(Class<? extends Store<? extends Serializable>> storeInterface) {
        super(storeInterface);
    }

    @Autowired
    public void setContext(ApplicationContext context) {
        this.context = context;
    }

    @Autowired
    public void setClient(BlobServiceClient client) {
        this.client = client;
    }

    @Autowired
    public void setStorePlacementService(PlacementService storePlacementService) {
        this.storePlacementService = storePlacementService;
    }

    @Autowired
    public void setResolver(AzureStorageBlobProtocolResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    protected void addProxyAdvice(ProxyFactory result, BeanFactory beanFactory) {
        if (versioning != null) {
            versioning.apply(result);
        }
    }

    @Override
    protected Object getContentStoreImpl() {
        Assert.state(context != null, "context must be specified");
        Assert.state(client != null, "client must be specified");
        Assert.state(storePlacementService != null, "placementService must be specified");
        Assert.state(resolver != null, "resolver must be specified");
        DefaultResourceLoader loader = new DefaultResourceLoader();
        loader.addProtocolResolver(resolver);

        return new DefaultAzureStorageImpl<>(context, loader, mappingContext, storePlacementService, client);
    }
}
