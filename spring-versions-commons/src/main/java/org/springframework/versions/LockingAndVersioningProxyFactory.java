package org.springframework.versions;

import org.jspecify.annotations.NullMarked;
import org.springframework.aop.framework.ProxyFactory;

@NullMarked
public interface LockingAndVersioningProxyFactory {
    void apply(ProxyFactory result);
}
