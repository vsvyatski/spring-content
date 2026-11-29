package internal.org.springframework.versions.jpa;

import internal.org.springframework.versions.AuthenticationFacade;
import internal.org.springframework.versions.LockingService;
import jakarta.persistence.EntityManager;
import org.aopalliance.aop.Advice;
import org.jspecify.annotations.NullMarked;
import org.springframework.aop.Advisor;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.versions.LockingAndVersioningProxyFactory;
import org.springframework.versions.interceptors.OptimisticLockingInterceptor;
import org.springframework.versions.interceptors.PessimisticLockingInterceptor;

import java.util.Objects;

@NullMarked
public class JpaLockingAndVersioningProxyFactoryImpl implements LockingAndVersioningProxyFactory {

    private final BeanFactory beanFactory;
    private final TransactionManager ptm;
    private final EntityManager em;
    private final LockingService locker;
    private final AuthenticationFacade auth;

    public JpaLockingAndVersioningProxyFactoryImpl(BeanFactory beanFactory,
                                                   TransactionManager ptm,
                                                   EntityManager em,
                                                   LockingService locker,
                                                   AuthenticationFacade auth) {
        this.beanFactory = Objects.requireNonNull(beanFactory, "Locking and Versioning requires a BeanFactory");
        this.ptm = Objects.requireNonNull(ptm, "Locking and Versioning requires a PlatformTransactionManager");
        this.em = Objects.requireNonNull(em, "Locking and Versioning requires an EntityManager");
        this.locker = Objects.requireNonNull(locker, "Locking and Versioning requires a locking service");
        this.auth = Objects.requireNonNull(auth, "Locking and Versioning requires an authentication service");
    }

    @Override
    public void apply(ProxyFactory proxy) {
        Objects.requireNonNull(proxy, "Locking and Versioning requires a ProxyFactory");
        addTransactionAdviceIfNeeded(proxy);
        proxy.addAdvice(new OptimisticLockingInterceptor(em));
        proxy.addAdvice(new PessimisticLockingInterceptor(locker, auth));
    }

    private void addTransactionAdviceIfNeeded(ProxyFactory proxy) {
        Advisor[] advisors = proxy.getAdvisors();
        for (Advisor advisor : advisors) {
            if (advisor.getAdvice() instanceof TransactionInterceptor) {
                return;
            }
        }
        proxy.addAdvice(transactionInterceptor());
    }

    private Advice transactionInterceptor() {
        TransactionInterceptor transactionInterceptor = new TransactionInterceptor();
        transactionInterceptor.setTransactionManager(this.ptm);
        transactionInterceptor.setTransactionAttributeSource(new AnnotationTransactionAttributeSource());
        transactionInterceptor.setBeanFactory(beanFactory);
        transactionInterceptor.afterPropertiesSet();
        return transactionInterceptor;
    }
}
