package internal.org.springframework.content.fs.config;

import internal.org.springframework.content.fs.store.DefaultFileSystemStoreImpl;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.Store;
import org.springframework.content.commons.store.factory.AbstractStoreFactoryBean;
import org.springframework.content.commons.utils.FileServiceImpl;
import org.springframework.content.commons.utils.PlacementService;
import org.springframework.content.fs.io.FileSystemResourceLoader;
import org.springframework.util.Assert;
import org.springframework.versions.LockingAndVersioningProxyFactory;

import java.io.Serializable;

public class FileSystemStoreFactoryBean extends AbstractStoreFactoryBean {

    private FileSystemResourceLoader loader;

    private PlacementService filesystemStorePlacementService;

    @Autowired(required = false)
    private LockingAndVersioningProxyFactory versioning;

    @Autowired(required = false)
    private MappingContext mappingContext;

    public FileSystemStoreFactoryBean(Class<? extends Store<? extends Serializable>> storeInterface) {
        super(storeInterface);
    }

    @Autowired
    public void setLoader(FileSystemResourceLoader loader) {
        Assert.notNull(loader, "resource loader cannot be null");
        this.loader = loader;
    }

    @Autowired
    public void setFilesystemStorePlacementService(PlacementService filesystemStorePlacementService) {
        Assert.notNull(filesystemStorePlacementService, "filesystemStorePlacementService cannot be null");
        this.filesystemStorePlacementService = filesystemStorePlacementService;
    }

    @Override
    protected void addProxyAdvice(ProxyFactory result, BeanFactory beanFactory) {
        if (versioning != null) {
            versioning.apply(result);
        }
    }

    @Override
    protected Object getContentStoreImpl() {
        Assert.state(loader != null, "resource loader cannot be null");
        Assert.state(filesystemStorePlacementService != null, "filesystemStorePlacementService cannot be null");
        return new DefaultFileSystemStoreImpl<>(loader, mappingContext, filesystemStorePlacementService,
            new FileServiceImpl());
    }
}
