package it.internal.org.springframework.content.rest.controllers;

import internal.org.springframework.content.rest.support.EmbeddedDualContentEntity;
import internal.org.springframework.content.rest.support.EmbeddedDualContentEntityRepository;
import internal.org.springframework.content.rest.support.EmbeddedDualContentEntityStore;
import internal.org.springframework.content.rest.support.StoreConfig;
import it.internal.org.springframework.content.rest.controllers.support.LastModifiedDateTests;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerIntegrationTest;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPaths;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPropertySource;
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
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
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
public class NestedContentPropertiesRestEndpointsIT {

    @Autowired
    private EmbeddedDualContentEntityRepository repository;
    @Autowired
    private EmbeddedDualContentEntityStore store;

    private EmbeddedDualContentEntity testEntity10;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @Nested
    @RestControllerIntegrationTest
    class NestedContentPropertiesRESTEndpoints {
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

                    testEntity10 = repository.save(new EmbeddedDualContentEntity());
                }

                @Test
                void shouldReturn404() throws Exception {
                    mvc.perform(
                            get(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/9999999/foo"))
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

                    testEntity10 = repository.save(new EmbeddedDualContentEntity());
                }

                @Test
                void shouldReturn404() throws Exception {
                    mvc.perform(
                            get(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/doesnotexist"))
                        .andExpect(status().isNotFound());
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given that it has no content")
            class HasNoContent {
                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID}/child")
                class GetContentProperty {
                    @BeforeEach
                    void setUp() {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());
                    }

                    @Test
                    void shouldReturn404() throws Exception {
                        mvc.perform(
                                get(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/child"))
                            .andExpect(status().isNotFound());
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("PUT to {repository ID}/child/content")
                class PutChildContent {
                    @BeforeEach
                    void setUp() {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());
                    }

                    @Test
                    void shouldCreateContent() throws Exception {
                        mvc.perform(
                                put(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/child/content")
                                    .content("Hello New Spring Content World!")
                                    .contentType(MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().is2xxSuccessful());

                        Optional<EmbeddedDualContentEntity> fetched = repository.findById(testEntity10.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getChild().contentId).isNotNull();
                        assertThat(fetched.get().getChild().contentLen).isEqualTo(31L);
                        assertThat(fetched.get().getChild().contentMimeType).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
                        try (InputStream actual = Objects
                            .requireNonNull(store.getResource(fetched.get(), PropertyPath.from("child/content")))
                            .getInputStream()) {
                            IOUtils.contentEquals(actual, new ByteArrayInputStream("Hello New Spring Content World!".getBytes()));
                        }

                        mvc.perform(
                                put(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/child/preview")
                                    .content("Hello New Spring Content Preview World!")
                                    .contentType(MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().is2xxSuccessful());

                        fetched = repository.findById(testEntity10.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getChild().getPreviewId()).isNotNull();
                        assertThat(fetched.get().getChild().getPreviewLen()).isEqualTo(39L);
                        assertThat(fetched.get().getChild().getPreviewMimeType()).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
                        try (InputStream actual = Objects
                            .requireNonNull(store.getResource(fetched.get(), PropertyPath.from("child/preview")))
                            .getInputStream()) {
                            IOUtils.contentEquals(actual, new ByteArrayInputStream("Hello New Spring Content Preview World!".getBytes()));
                        }
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("PUT to {repository ID}/child/content with JSON content")
                class PutChildContentWithJsonContent {
                    @BeforeEach
                    void setUp() {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());
                    }

                    @Test
                    void shouldSetContentAndReturn201() throws Exception {
                        String content = "{\"content\":\"Hello New Spring Content World!\"}";
                        mvc.perform(
                                put(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/child/content")
                                    .content(content)
                                    .contentType(MediaType.APPLICATION_JSON_VALUE))
                            .andExpect(status().isCreated());

                        Optional<EmbeddedDualContentEntity> fetched = repository.findById(testEntity10.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getChild().getContentId()).isNotNull();
                        assertThat(fetched.get().getChild().getContentLen()).isEqualTo(45L);
                        assertThat(fetched.get().getChild().getContentMimeType()).isEqualTo(MediaType.APPLICATION_JSON_VALUE);
                        try (InputStream actual = Objects
                            .requireNonNull(store.getResource(fetched.get(), PropertyPath.from("child/content")))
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
                @DisplayName("GET to {repository ID}/child/content")
                class GetContentProperty {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity10.getChild().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity10, PropertyPath.from("child/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity10, PropertyPath.from("child/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity10 = repository.save(testEntity10);
                    }

                    @Test
                    void shouldReturnContent() throws Exception {
                        MockHttpServletResponse response = mvc
                            .perform(get(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/child/content")
                                .accept(MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().isOk())
                            .andExpect(header().string("etag", is(format("\"%s\"", testEntity10.getVersion()))))
                            .andExpect(header().string("last-modified", LastModifiedDateTests
                                .isWithinASecond(testEntity10.getModifiedDate())))
                            .andReturn().getResponse();

                        assertThat(response).isNotNull();
                        assertThat(response.getContentAsString()).isEqualTo(TestSupportData.SAMPLE_TEXT_PAYLOAD);
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID}/child/content with a MIME type that matches a renderer")
                class GetContentPropertyWithMimeTypeThatMatchesRenderer {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity10.getChild().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity10, PropertyPath.from("child/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity10, PropertyPath.from("child/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity10 = repository.save(testEntity10);
                    }

                    @Test
                    void shouldReturnRenditionAnd200() throws Exception {
                        MockHttpServletResponse response = mvc
                            .perform(get(
                                RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId()
                                    + "/child/content")
                                .accept(MediaType.TEXT_HTML_VALUE))
                            .andExpect(status().isOk()).andReturn()
                            .getResponse();

                        assertThat(response).isNotNull();
                        assertThat(response.getContentAsString()).isEqualTo(TestSupportData.SAMPLE_REST_HTML_RENDITION_BODY);
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("GET to {repository ID}/child/content with multiple MIME types the last of which matches content")
                class GetWhenLastAcceptedMimeTypeMatches {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity10.getChild().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity10, PropertyPath.from("child/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity10, PropertyPath.from("child/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity10 = repository.save(testEntity10);
                    }

                    @Test
                    void shouldReturnOriginalContentAnd200() throws Exception {
                        MockHttpServletResponse response = mvc
                            .perform(get(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/"
                                + testEntity10.getId()
                                + "/child/content").accept(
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
                @DisplayName("PUT to {repository ID}/child/content")
                class PutContentProperty {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity10.getChild().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity10, PropertyPath.from("child/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity10, PropertyPath.from("child/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity10 = repository.save(testEntity10);
                    }

                    @Test
                    void shouldCreateContent() throws Exception {
                        mvc.perform(
                                put(RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/child/content")
                                    .content("Hello New Spring Content World!")
                                    .contentType(MediaType.TEXT_PLAIN_VALUE))
                            .andExpect(status().is2xxSuccessful());

                        Optional<EmbeddedDualContentEntity> fetched = repository
                            .findById(testEntity10.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getChild().contentId).isNotNull();
                        assertThat(fetched.get().getChild().contentLen).isEqualTo(31L);
                        assertThat(fetched.get().getChild().contentMimeType).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
                    }
                }

                @Nested
                @RestControllerIntegrationTest
                @DisplayName("DELETE to {repository ID}/child/content")
                class DeleteContentProperty {
                    @BeforeEach
                    void setUp() throws IOException {
                        mvc = MockMvcBuilders.webAppContextSetup(context).build();

                        testEntity10 = repository.save(new EmbeddedDualContentEntity());

                        String content = TestSupportData.SAMPLE_TEXT_PAYLOAD;
                        testEntity10.getChild().contentMimeType = MediaType.TEXT_PLAIN_VALUE;
                        UUID contentId = UUID.randomUUID();
                        store.associate(testEntity10, PropertyPath.from("child/content"), contentId);
                        WritableResource r = (WritableResource) Objects
                            .requireNonNull(store.getResource(testEntity10, PropertyPath.from("child/content")));
                        try (OutputStream out = r.getOutputStream()) {
                            out.write(content.getBytes());
                        }
                        testEntity10 = repository.save(testEntity10);
                    }

                    @Test
                    void shouldDeleteContent() throws Exception {
                        mvc.perform(delete(
                                RestControllerItPaths.CONTENT_API + "/embeddedDualContentEntities/" + testEntity10.getId() + "/child/content"))
                            .andExpect(status().isNoContent());

                        Optional<EmbeddedDualContentEntity> fetched = repository.findById(testEntity10.getId());
                        assertThat(fetched.isPresent()).isTrue();
                        assertThat(fetched.get().getChild().contentId).isNull();
                        assertThat(fetched.get().getChild().contentLen).isNull();
                        assertThat(fetched.get().getChild().contentMimeType).isNull();
                    }
                }
            }
        }

        @Nested
        @RestControllerIntegrationTest
        @DisplayName("Given a POST to the entity endpoint with a multipart form request")
        class PostEntityEndpointWithMultipartFormRequest {
            @BeforeEach
            void setUp() {
                mvc = MockMvcBuilders.webAppContextSetup(context).build();
            }

            @Test
            void shouldCreateNewEntityAndItsContentAndRespondWith201Created() throws Exception {
                // assert content does not exist
                String content = "This is some new content";
                String previewContent = "This is some new preview content";

                MockMultipartFile file1 = new MockMultipartFile("child/content", "filename.txt", MediaType.TEXT_PLAIN_VALUE, content.getBytes());
                MockMultipartFile file2 = new MockMultipartFile("child/preview", "preview.txt", MediaType.TEXT_PLAIN_VALUE, previewContent.getBytes());

                // POST the new content
                MockHttpServletResponse response = mvc.perform(multipart(RestControllerItPaths.DATA_REST + "/embeddedDualContentEntities")
                        .file(file1)
                        .file(file2)
                        .param("name", "foo"))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse();

                String location = response.getHeader("Location");
                assertThat(location).isNotNull();

                // assert that it now exists
                response = mvc.perform(get(RestControllerItPaths.storeFromDataRestLocation(location, "/child/content"))
                        .accept(MediaType.TEXT_PLAIN_VALUE))
                    .andExpect(status().isOk())
                    .andReturn().getResponse();

                assertThat(response.getContentAsString()).isEqualTo(content);

                response = mvc.perform(get(RestControllerItPaths.storeFromDataRestLocation(location, "/child/preview"))
                        .accept(MediaType.TEXT_PLAIN_VALUE))
                    .andExpect(status().isOk())
                    .andReturn().getResponse();

                assertThat(response.getContentAsString()).isEqualTo(previewContent);
            }
        }
    }
}
