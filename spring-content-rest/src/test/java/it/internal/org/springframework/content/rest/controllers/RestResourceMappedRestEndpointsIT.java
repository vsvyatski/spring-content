package it.internal.org.springframework.content.rest.controllers;

import org.springframework.http.MediaType;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerIntegrationTest;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPaths;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPropertySource;
import internal.org.springframework.content.rest.support.RestTestMediaTypes;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import internal.org.springframework.content.rest.support.RestResourcePackageEntity;
import internal.org.springframework.content.rest.support.RestResourcePackageEntityRepository;
import internal.org.springframework.content.rest.support.RestResourcePackageEntityStore;
import internal.org.springframework.content.rest.support.StoreConfig;
import it.internal.org.springframework.content.rest.controllers.support.LastModifiedDateTests;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.property.PropertyPath;
import org.springframework.content.rest.config.HypermediaConfiguration;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.content.test.support.TestSupportData;
import org.springframework.core.io.WritableResource;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebAppConfiguration
@ContextConfiguration(classes = {
    StoreConfig.class, DelegatingWebMvcConfiguration.class, RepositoryRestMvcConfiguration.class,
    RestConfiguration.class, HypermediaConfiguration.class
})
@Transactional
@ActiveProfiles("store")
@RestControllerItPropertySource
@ExtendWith(SpringExtension.class)
@RestControllerIntegrationTest
public class RestResourceMappedRestEndpointsIT {

    @Autowired
    private RestResourcePackageEntityRepository repo;
    @Autowired
    private RestResourcePackageEntityStore store;

    private RestResourcePackageEntity testEntity11;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    private Object parse(Map<String, Object> obj, String... path) {
        if (path.length == 0) {
            return obj;
        }
        Object current = obj.get(path[0]);
        if (path.length == 1) {
            return current;
        }
        if (current instanceof Map<?, ?> nested) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) nested;
            return parse(map, Arrays.copyOfRange(path, 1, path.length));
        }
        return current;
    }

    @Nested
    @RestControllerIntegrationTest
    class RestResourceMappedRESTEndpoints {
        @Nested
        @RestControllerIntegrationTest
        @DisplayName("Given an entity with a simple content property")
        class EntityWithSimpleContentProperty {
            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given a request to a non-existent entity")
            class NonExistentEntity {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    testEntity11 = repo.save(new RestResourcePackageEntity());
                }

                @Test
                void shouldReturn404() throws Exception {
                    mvc.perform(
                            get(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/9999999/package/content"))
                        .andExpect(status().isNotFound());
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given a request to a non-existent content property")
            class NonExistentContentProperty {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    testEntity11 = repo.save(new RestResourcePackageEntity());
                }

                @Test
                void shouldReturn404() throws Exception {
                    mvc.perform(
                            get(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/doesnotexist"))
                        .andExpect(status().isNotFound());
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given that it has no content")
            class HasNoContent {
                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID}/package/content")
                class GetContentProperty {
                    @BeforeEach
                    void setUp() {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());
                    }

                    @Test
                    void shouldReturn404() throws Exception {
                        mvc.perform(
                                get(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content"))
                            .andExpect(status().isNotFound());
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("PUT to {repository ID}/package/content")
                class PutContentProperty {
                    @BeforeEach
                    void setUp() {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());
                    }

                    @Test
                    void shouldCreateContent() throws Exception {
                        mvc.perform(
                                put(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content")
                                    .content("Hello New Spring Content World!")
                                    .contentType(MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().is2xxSuccessful());

                        Optional<RestResourcePackageEntity> fetched = repo.findById(testEntity11.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getContentPackage().contentId).isNotNull();
                        assertThat(fetched.get().getContentPackage().contentLen).isEqualTo(31L);
                        assertThat(fetched.get().getContentPackage().contentMimeType).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
                        try (InputStream actual = Objects
                            .requireNonNull(store.getResource(fetched.get(), PropertyPath.from("contentPackage/content")))
                            .getInputStream()) {
                            IOUtils.contentEquals(actual, new ByteArrayInputStream("Hello New Spring Content World!".getBytes()));
                        }
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("PUT to {repository ID}/package/content with JSON content")
                class PutPackageContentWithJsonContent {
                    @BeforeEach
                    void setUp() {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());
                    }

                    @Test
                    void shouldSetContentAndReturn201() throws Exception {
                        String content = "{\"content\":\"Hello New Spring Content World!\"}";
                        mvc.perform(
                                put(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content")
                                    .content(content)
                                    .contentType(MediaType.APPLICATION_JSON_VALUE))
                            .andExpect(status().isCreated());

                        Optional<RestResourcePackageEntity> fetched = repo.findById(testEntity11.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getContentPackage().getContentId()).isNotNull();
                        assertThat(fetched.get().getContentPackage().getContentLen()).isEqualTo(45L);
                        assertThat(fetched.get().getContentPackage().getContentMimeType()).isEqualTo(MediaType.APPLICATION_JSON_VALUE);
                        try (InputStream actual = Objects
                            .requireNonNull(store.getResource(fetched.get(), PropertyPath.from("contentPackage/content")))
                            .getInputStream()) {
                            IOUtils.contentEquals(actual, new ByteArrayInputStream(content.getBytes()));
                        }
                    }
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given that it has content")
            class HasContent {
                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID} accepting HAL JSON")
                class GetAcceptingHalJson {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity11.getContentPackage().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity11, PropertyPath.from("contentPackage/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity11, PropertyPath.from("contentPackage/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity11 = repo.save(testEntity11);
                    }

                    @Test
                    void shouldReturnMappedContentLinks() throws Exception {
                        MockHttpServletResponse res = mvc.perform(
                                get(RestControllerItPaths.DATA_REST + "/restResourcePackageEntities/" + testEntity11.getId())
                                    .accept(RestTestMediaTypes.APPLICATION_HAL_JSON_VALUE))
                            .andExpect(status().is2xxSuccessful())
                            .andReturn().getResponse();

                        ObjectMapper mapper = new ObjectMapper();
                        Map<String, Object> obj = mapper.readValue(res.getContentAsString(),
                            new TypeReference<>() {
                            });

                        Object val = parse(obj, "_links", "package/content", "href");
                        assertThat(val).isNotNull();
                        assertThat(val.toString()).matches(
                            "http://localhost" + RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/.*/package/content");
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID}/package/content")
                class GetContentProperty {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity11.getContentPackage().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity11, PropertyPath.from("contentPackage/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity11, PropertyPath.from("contentPackage/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity11 = repo.save(testEntity11);
                    }

                    @Test
                    void shouldReturnContent() throws Exception {
                        MockHttpServletResponse response = mvc
                            .perform(get(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content")
                                .accept(MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().isOk())
                            .andExpect(header().string("etag", is(format("\"%s\"", testEntity11.getVersion()))))
                            .andExpect(header().string("last-modified", LastModifiedDateTests
                                .isWithinASecond(testEntity11.getModifiedDate())))
                            .andReturn().getResponse();

                        assertThat(response).isNotNull();
                        assertThat(response.getContentAsString()).isEqualTo(TestSupportData.SAMPLE_TEXT_PAYLOAD);
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID}/package/content with a MIME type that matches a renderer")
                class GetContentPropertyWithMimeTypeThatMatchesRenderer {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity11.getContentPackage().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity11, PropertyPath.from("contentPackage/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity11, PropertyPath.from("contentPackage/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity11 = repo.save(testEntity11);
                    }

                    @Test
                    void shouldReturnRenditionAnd200() throws Exception {
                        MockHttpServletResponse response = mvc
                            .perform(get(
                                RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content")
                                .accept(MediaType.TEXT_HTML_VALUE))
                            .andExpect(status().isOk()).andReturn()
                            .getResponse();

                        assertThat(response).isNotNull();
                        assertThat(response.getContentAsString()).isEqualTo(TestSupportData.SAMPLE_REST_HTML_RENDITION_BODY);
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID}/package/content with multiple MIME types the last of which matches content")
                class GetWhenLastAcceptedMimeTypeMatches {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity11.getContentPackage().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity11, PropertyPath.from("contentPackage/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity11, PropertyPath.from("contentPackage/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity11 = repo.save(testEntity11);
                    }

                    @Test
                    void shouldReturnOriginalContentAnd200() throws Exception {
                        MockHttpServletResponse response = mvc
                            .perform(get(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content").accept(
                                MediaType.TEXT_XML_VALUE,
                                MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().isOk()).andReturn()
                            .getResponse();

                        assertThat(response).isNotNull();
                        assertThat(response.getContentAsString()).isEqualTo(TestSupportData.SAMPLE_TEXT_PAYLOAD);
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("PUT to {repository ID}/package/content")
                class PutContentProperty {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity11.getContentPackage().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity11, PropertyPath.from("contentPackage/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity11, PropertyPath.from("contentPackage/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity11 = repo.save(testEntity11);
                    }

                    @Test
                    void shouldCreateContent() throws Exception {
                        mvc.perform(
                                put(RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content")
                                    .content("Hello New Spring Content World!")
                                    .contentType(MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().is2xxSuccessful());

                        Optional<RestResourcePackageEntity> fetched = repo.findById(testEntity11.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getContentPackage().contentId).isNotNull();
                        assertThat(fetched.get().getContentPackage().contentLen).isEqualTo(31L);
                        assertThat(fetched.get().getContentPackage().contentMimeType).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("DELETE to {repository ID}/package/content")
                class DeleteContentProperty {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity11 = repo.save(new RestResourcePackageEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity11.getContentPackage().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity11, PropertyPath.from("contentPackage/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity11, PropertyPath.from("contentPackage/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity11 = repo.save(testEntity11);
                    }

                    @Test
                    void shouldDeleteContent() throws Exception {
                        mvc.perform(delete(
                                RestControllerItPaths.CONTENT_API + "/restResourcePackageEntities/" + testEntity11.getId() + "/package/content"))
                            .andExpect(status().isNoContent());

                        Optional<RestResourcePackageEntity> fetched = repo.findById(testEntity11.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getContentPackage().contentId).isNull();
                        assertThat(fetched.get().getContentPackage().contentLen).isNull();
                        assertThat(fetched.get().getContentPackage().contentMimeType).isNull();
                    }
                }
            }
        }
    }
}
