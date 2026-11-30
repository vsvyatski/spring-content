package org.springframework.content.commons.utils;

import org.jspecify.annotations.Nullable;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;

public class ReflectionServiceImpl implements ReflectionService {

    public ReflectionServiceImpl() {
    }

    @Override
    public void invokeMethod(Method method, Object target, Object... args) {
        ReflectionUtils.invokeMethod(method, target, args);
    }

    @Override
    public @Nullable Object invokeMethodReturning(Method method, Object target, Object... args) {
        return ReflectionUtils.invokeMethod(method, target, args);
    }
}
