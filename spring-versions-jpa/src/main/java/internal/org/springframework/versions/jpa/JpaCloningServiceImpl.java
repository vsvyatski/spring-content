package internal.org.springframework.versions.jpa;

import org.springframework.util.ClassUtils;
import org.springframework.versions.LockingAndVersioningException;

import java.lang.reflect.Constructor;

import static java.lang.String.format;

public class JpaCloningServiceImpl implements CloningService {

    @Override
    public Object clone(Object entity) {

        Class<?> clazz = entity.getClass();
        Constructor<?> copyCtor = ClassUtils.getConstructorIfAvailable(clazz, clazz);
        if (copyCtor == null) {
            throw new LockingAndVersioningException(format("no copy constructor: %s", clazz.getCanonicalName()));
        }

        try {
            return copyCtor.newInstance(entity);
        } catch (Exception e) {
            throw new LockingAndVersioningException("copy constructor failed", e);
        }
    }
}
