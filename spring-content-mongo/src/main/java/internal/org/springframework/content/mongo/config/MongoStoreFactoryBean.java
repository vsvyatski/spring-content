package internal.org.springframework.content.mongo.config;

import internal.org.springframework.content.mongo.store.DefaultMongoStoreImpl;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.Store;
import org.springframework.content.commons.store.factory.AbstractStoreFactoryBean;
import org.springframework.content.commons.utils.PlacementService;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.util.Assert;
import org.springframework.versions.LockingAndVersioningProxyFactory;

import java.io.Serializable;

public class MongoStoreFactoryBean extends AbstractStoreFactoryBean {

    @Autowired
    private GridFsTemplate fsTemplate;

    @Autowired
    private PlacementService mongoStorePlacementService;

    @Autowired(required = false)
    private MappingContext mappingContext;

    @Autowired(required = false)
    private LockingAndVersioningProxyFactory versioning;

    protected MongoStoreFactoryBean(Class<? extends Store<? extends Serializable>> storeInterface) {
        super(storeInterface);
    }

    @Override
    protected void addProxyAdvice(ProxyFactory result, BeanFactory beanFactory) {
        if (versioning != null) {
            versioning.apply(result);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet();
    }

    @Override
    protected Object getContentStoreImpl() {
        Assert.state(fsTemplate != null, "fsTemplate cannot be null");
        Assert.state(mongoStorePlacementService != null, "mongoStorePlacementService cannot be null");
        return new DefaultMongoStoreImpl<>(fsTemplate, mappingContext, mongoStorePlacementService);
    }
}
