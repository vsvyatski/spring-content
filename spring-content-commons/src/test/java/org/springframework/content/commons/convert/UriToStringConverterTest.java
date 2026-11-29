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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.content.commons.utils.PlacementServiceImpl;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

class UriToStringConverterTest {

    @Test
    @DisplayName("convert returns URI string form")
    void convertReturnsStringForm() {
        URI uri = URI.create("file:///tmp/content");
        assertThat(new UriToStringConverter().convert(uri)).isEqualTo("file:///tmp/content");
    }

    @Test
    @DisplayName("registers with PlacementServiceImpl without generic introspection failure")
    void registersWithPlacementService() {
        PlacementServiceImpl placementService = new PlacementServiceImpl();
        placementService.addConverter(new UriToStringConverter());
        assertThat(placementService.convert(uri, String.class)).isEqualTo("file:///tmp");
    }

    private static final URI uri = URI.create("file:///tmp");
}