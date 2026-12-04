package org.springframework.content.commons.config;

import org.springframework.core.convert.converter.ConverterRegistry;

/**
 * Callback for registering custom placement {@link org.springframework.core.convert.converter.Converter} instances
 * on a backend {@linkplain org.springframework.content.commons.utils.PlacementService placement service}.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public interface StorageConfigurer {

    /**
     * Registers storage-specific {@link org.springframework.core.convert.converter.Converter} types.
     */
    void configureStorageConverters(ConverterRegistry registry);
}
