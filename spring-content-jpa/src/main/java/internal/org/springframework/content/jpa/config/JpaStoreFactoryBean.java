package internal.org.springframework.content.jpa.config;

import internal.org.springframework.content.jpa.io.DelegatingBlobResourceLoader;
import internal.org.springframework.content.jpa.store.DefaultJpaStoreImpl;
import org.aopalliance.aop.Advice;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.Store;
import org.springframework.content.commons.store.factory.AbstractStoreFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.util.Assert;

import java.io.Serializable;

public class JpaStoreFactoryBean extends AbstractStoreFactoryBean {

    @Autowired
    private DelegatingBlobResourceLoader blobResourceLoader;

    @Autowired(required = false)
    private MappingContext mappingContext;

    @Autowired(required = false)
    private Integer copyBufferSize;

    protected JpaStoreFactoryBean(Class<? extends Store<? extends Serializable>> storeInterface) {
        super(storeInterface);
    }

    @Override
    protected Object getContentStoreImpl() {
        Assert.state(blobResourceLoader != null, "blobResourceLoader cannot be null");
        int bufferSize = copyBufferSize != null ? copyBufferSize : 4096;
        return new DefaultJpaStoreImpl<>(blobResourceLoader, mappingContext, bufferSize);
    }

    @Override
    protected void addProxyAdvice(ProxyFactory result, BeanFactory beanFactory) {
        super.addProxyAdvice(result, beanFactory);

        PlatformTransactionManager ptm =
            beanFactory.getBeanProvider(PlatformTransactionManager.class).getIfAvailable();
        result.addAdvice(transactionInterceptor(ptm, beanFactory));
    }

    protected Advice transactionInterceptor(PlatformTransactionManager ptm, BeanFactory beanFactory) {
        TransactionInterceptor transactionInterceptor = new TransactionInterceptor();
        transactionInterceptor.setTransactionManager(ptm);
        transactionInterceptor.setTransactionAttributeSource(new AnnotationTransactionAttributeSource());
        transactionInterceptor.setBeanFactory(beanFactory);
        transactionInterceptor.afterPropertiesSet();
        return transactionInterceptor;
    }
}
