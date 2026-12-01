/*
 * Copyright 2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.content.commons.convert;

import org.jspecify.annotations.NonNull;
import org.springframework.core.convert.converter.Converter;

import java.net.URI;

/**
 * {@link Converter} from {@link URI} to {@link String} for {@link org.springframework.content.commons.utils.PlacementService}.
 * Use this type instead of a lambda or method reference: {@link org.springframework.content.commons.utils.PlacementServiceImpl}
 * resolves {@code Converter&lt;S, T&gt;} type parameters from the converter class, which synthetic lambda classes do not
 * always expose on newer JDKs.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public final class UriToStringConverter implements Converter<URI, String> {

    @Override
    public String convert(@NonNull URI source) {
        return source.toString();
    }
}