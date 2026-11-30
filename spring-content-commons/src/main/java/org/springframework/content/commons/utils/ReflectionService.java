package org.springframework.content.commons.utils;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

public interface ReflectionService {

    void invokeMethod(Method method, Object target, Object... args);

    @Nullable
    Object invokeMethodReturning(Method method, Object target, Object... args);
}
