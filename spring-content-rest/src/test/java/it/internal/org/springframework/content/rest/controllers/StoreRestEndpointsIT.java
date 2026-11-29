package it.internal.org.springframework.content.rest.controllers;

import internal.org.springframework.content.rest.support.StoreConfig;
import internal.org.springframework.content.rest.support.TestStore;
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
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.core.io.Resource;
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
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebAppConfiguration
@ContextConfiguration(classes = {
    StoreConfig.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, RestConfiguration.class
})
@Transactional
@ActiveProfiles("store")
@RestControllerItPropertySource
@ExtendWith(SpringExtension.class)
@RestControllerIntegrationTest
public class StoreRestEndpointsIT {

    @Autowired
    TestStore store;
    @Autowired
    private WebApplicationContext context;
    private MockMvc mvc;
    private String path;
    private String request;

    @Nested
    @RestControllerIntegrationTest
    class StoreRestEndpoints {
        @Nested
        @RestControllerIntegrationTest
        @DisplayName("Given a root resource path")
        class RootResourcePath {
            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given a GET request to that path")
            class GetThatPath {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    path = "/" + UUID.randomUUID() + ".txt";
                    request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                }

                @Test
                void shouldReturn404() throws Exception {
                    mvc.perform(get(request)).andExpect(status().isNotFound());
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given a POST to that path with content")
            class PostThatPathWithContent {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    path = "/" + UUID.randomUUID() + ".txt";
                    request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                }

                @Test
                void shouldSetContentAndReturn201() throws Exception {
                    String content = "New multi-part content";

                    mvc.perform(multipart(request).file(new MockMultipartFile("file",
                            "test-file.txt", MediaType.TEXT_PLAIN_VALUE, content.getBytes())))
                        .andExpect(status().isCreated());

                    Resource r = Objects.requireNonNull(store.getResource(path));
                    assertThat(IOUtils.contentEquals(
                        new ByteArrayInputStream("New multi-part content".getBytes()),
                        r.getInputStream())).isTrue();
                    assertThat(r.contentLength()).isEqualTo(Long.valueOf(content.length()));
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given a DELETE request to that path")
            class DeleteThatPath {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    path = "/" + UUID.randomUUID() + ".txt";
                    request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                }

                @Test
                void shouldReturn404() throws Exception {
                    mvc.perform(delete(request)).andExpect(status().isNotFound());
                }
            }
        }

        @Nested
        @RestControllerIntegrationTest
        @DisplayName("Given a root resource")
        class RootResource {
            @BeforeEach
            void setUp() throws IOException {
                mvc = MockMvcBuilders.webAppContextSetup(context).build();

                path = "/" + UUID.randomUUID() + ".txt";
                request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                Resource r = Objects.requireNonNull(store.getResource(path));
                if (r instanceof WritableResource) {
                    IOUtils.copy(
                        new ByteArrayInputStream("Existing content".getBytes()),
                        ((WritableResource) r).getOutputStream());
                }
            }

            @Test
            void shouldReturnResourceContent() throws Exception {
                MockHttpServletResponse response = mvc.perform(get(request))
                    .andExpect(status().isOk()).andReturn().getResponse();

                assertThat(response).isNotNull();
                assertThat(response.getContentAsString()).isEqualTo("Existing content");
            }

            @Test
            void shouldReturnByteRangeWhenRequested() throws Exception {
                MockHttpServletResponse response = mvc
                    .perform(get(request).header("range", "bytes=9-12"))
                    .andExpect(status().isPartialContent()).andReturn()
                    .getResponse();

                assertThat(response).isNotNull();
                assertThat(response.getContentAsString()).isEqualTo("cont");
            }

            @Test
            void shouldOverwriteResourceContent() throws Exception {
                mvc.perform(put(request).content("New Existing content")
                    .contentType(MediaType.TEXT_PLAIN_VALUE)).andExpect(status().isOk());

                Resource r = Objects.requireNonNull(store.getResource(path));
                assertThat(IOUtils.contentEquals(
                    new ByteArrayInputStream("New Existing content".getBytes()),
                    r.getInputStream())).isTrue();
            }

            @Test
            void shouldDeleteResource() throws Exception {
                mvc.perform(delete(request)).andExpect(status().isNoContent());

                Resource r = Objects.requireNonNull(store.getResource(path));
                assertThat(r.exists()).isFalse();
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("POST to store path with multipart form data")
            class PostStorePathWithMultiPartFormData {
                @BeforeEach
                void setUp() throws IOException {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    path = "/" + UUID.randomUUID() + ".txt";
                    request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                    Resource r = Objects.requireNonNull(store.getResource(path));
                    if (r instanceof WritableResource) {
                        IOUtils.copy(
                            new ByteArrayInputStream("Existing content".getBytes()),
                            ((WritableResource) r).getOutputStream());
                    }
                }

                @Test
                void shouldOverwriteContentAndReturn200() throws Exception {
                    String content = "New multi-part content";

                    mvc.perform(multipart(request).file(new MockMultipartFile("file",
                            "tests-file.txt", MediaType.TEXT_PLAIN_VALUE, content.getBytes())))
                        .andExpect(status().isOk());

                    Resource r = Objects.requireNonNull(store.getResource(path));
                    assertThat(IOUtils.contentEquals(
                        new ByteArrayInputStream(
                            "New multi-part content".getBytes()),
                        r.getInputStream())).isTrue();
                    assertThat(r.contentLength()).isEqualTo(Long.valueOf(content.length()));
                }
            }
        }

        @Nested
        @RestControllerIntegrationTest
        @DisplayName("Given a nested resource")
        class NestedResource {
            @BeforeEach
            void setUp() throws IOException {
                mvc = MockMvcBuilders.webAppContextSetup(context).build();

                path = "/a/b/" + UUID.randomUUID() + ".txt";
                request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                Resource r = Objects.requireNonNull(store.getResource(path));
                if (r instanceof WritableResource) {
                    IOUtils.copy(
                        new ByteArrayInputStream("Existing content".getBytes()),
                        ((WritableResource) r).getOutputStream());
                }
            }

            @Test
            void shouldReturnResourceContent() throws Exception {
                MockHttpServletResponse response = mvc.perform(get(request))
                    .andExpect(status().isOk()).andReturn().getResponse();

                assertThat(response).isNotNull();
                assertThat(response.getContentAsString()).isEqualTo("Existing content");
            }

            @Test
            void shouldReturnByteRangeWhenRequested() throws Exception {
                MockHttpServletResponse response = mvc
                    .perform(get(request).header("range", "bytes=9-12"))
                    .andExpect(status().isPartialContent()).andReturn()
                    .getResponse();

                assertThat(response).isNotNull();
                assertThat(response.getContentAsString()).isEqualTo("cont");
            }

            @Test
            void shouldOverwriteResourceContent() throws Exception {
                mvc.perform(put(request).content("New Existing content")
                    .contentType(MediaType.TEXT_PLAIN_VALUE)).andExpect(status().isOk());

                Resource r = Objects.requireNonNull(store.getResource(path));
                assertThat(IOUtils.contentEquals(
                    new ByteArrayInputStream("New Existing content".getBytes()),
                    r.getInputStream())).isTrue();
            }

            @Test
            void shouldDeleteResource() throws Exception {
                mvc.perform(delete(request)).andExpect(status().isNoContent());

                Resource r = Objects.requireNonNull(store.getResource(path));
                assertThat(r.exists()).isFalse();
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given a typical browser request")
            class TypicalBrowserRequest {
                @BeforeEach
                void setUp() throws IOException {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    path = "/a/b/" + UUID.randomUUID() + ".txt";
                    request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                    Resource r = Objects.requireNonNull(store.getResource(path));
                    if (r instanceof WritableResource) {
                        IOUtils.copy(
                            new ByteArrayInputStream("Existing content".getBytes()),
                            ((WritableResource) r).getOutputStream());
                    }
                }

                @Test
                void shouldReturnResourceContent() throws Exception {
                    MockHttpServletResponse response = mvc
                        .perform(get(request).accept(MediaType.TEXT_HTML_VALUE,
                            "application/xhtml+xml", "application/xml;q=0.9",
                            "image/webp", "image/apng", "*/*;q=0.8"))
                        .andExpect(status().isOk()).andReturn().getResponse();

                    assertThat(response).isNotNull();
                    assertThat(response.getContentAsString()).isEqualTo("Existing content");
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("POST to store path with multipart form data")
            class PostStorePathWithMultiPartFormData {
                @BeforeEach
                void setUp() throws IOException {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();

                    path = "/a/b/" + UUID.randomUUID() + ".txt";
                    request = RestControllerItPaths.CONTENT_API + "/testStore" + path;
                    Resource r = Objects.requireNonNull(store.getResource(path));
                    if (r instanceof WritableResource) {
                        IOUtils.copy(new ByteArrayInputStream("Existing content".getBytes()),
                            ((WritableResource) r).getOutputStream());
                    }
                }

                @Test
                void shouldOverwriteContentAndReturn200() throws Exception {
                    String content = "New multi-part content";

                    mvc.perform(multipart(request).file(new MockMultipartFile("file",
                            "tests-file.txt", MediaType.TEXT_PLAIN_VALUE, content.getBytes())))
                        .andExpect(status().isOk());

                    Resource r = Objects.requireNonNull(store.getResource(path));
                    assertThat(IOUtils.contentEquals(
                        new ByteArrayInputStream("New multi-part content".getBytes()), r.getInputStream())).isTrue();
                    assertThat(r.contentLength()).isEqualTo(Long.valueOf(content.length()));
                }
            }
        }
    }
}
