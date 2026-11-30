package org.springframework.content.commons.utils;

import org.jspecify.annotations.NullMarked;
import org.springframework.content.commons.config.ContentPropertyInfo;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.support.ConfigurableConversionService;

import java.io.Serializable;

@NullMarked
public interface PlacementService extends ConfigurableConversionService {

    /**
     * Registers a {@link ContentPropertyInfo} converter when the implementation cannot infer types (e.g. lambdas).
     */
    <E, SID extends Serializable, T> void addContentPropertyInfoConverter(
        Class<E> entityType, Class<SID> contentIdType, Class<T> targetType,
        Converter<? super ContentPropertyInfo<E, SID>, ? extends T> converter
    );
}
