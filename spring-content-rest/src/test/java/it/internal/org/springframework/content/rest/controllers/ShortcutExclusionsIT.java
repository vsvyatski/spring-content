package it.internal.org.springframework.content.rest.controllers;

import com.theoryinpractise.halbuilder.api.ReadableRepresentation;
import com.theoryinpractise.halbuilder.api.RepresentationFactory;
import com.theoryinpractise.halbuilder.standard.StandardRepresentationFactory;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerIntegrationTest;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPaths;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPropertySource;
import internal.org.springframework.content.rest.support.JsonMappedContentEntity;
import internal.org.springframework.content.rest.support.JsonMappedContentEntityRepository;
import internal.org.springframework.content.rest.support.config.JpaInfrastructureConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.content.fs.config.EnableFileSystemStores;
import org.springframework.content.fs.io.FileSystemResourceLoader;
import org.springframework.content.rest.config.ContentRestConfigurer;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import internal.org.springframework.content.rest.support.RestTestMediaTypes;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

import java.io.File;
import java.io.StringReader;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebAppConfiguration
@ContextConfiguration(classes = {
    ShortcutExclusionsIT.Config.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, RestConfiguration.class
})
@Transactional
@RestControllerItPropertySource
@ExtendWith(SpringExtension.class)
@RestControllerIntegrationTest
public class ShortcutExclusionsIT {

    @Autowired
    private JsonMappedContentEntityRepository repo;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    private JsonMappedContentEntity testEntity;

    @Configuration
    @EnableJpaRepositories(basePackages = "internal.org.springframework.content.rest.support")
    @EnableTransactionManagement
    @EnableFileSystemStores(basePackages = "internal.org.springframework.content.rest.support")
    public static class Config extends JpaInfrastructureConfig {

        @Bean
        ContentRestConfigurer contentRestConfigurer(
            @Value("${spring.content.rest.it.base-uri:}") String contentBaseUri) {
            return config -> {
                config.shortcutExclusions().exclude("GET", MediaType.ALL);
                if (org.springframework.util.StringUtils.hasText(contentBaseUri)) {
                    config.setBaseUri(URI.create(contentBaseUri));
                }
            };
        }

        @Bean
        RepositoryRestConfigurer repositoryRestConfigurer(
            @Value("${spring.data.rest.it.base-path:/api}") String dataRestBasePath) {
            return RepositoryRestConfigurer.withConfig((config, corsRegistry) -> config.setBasePath(dataRestBasePath));
        }

        @Bean
        FileSystemResourceLoader fileSystemResourceLoader() {
            return new FileSystemResourceLoader(filesystemRoot().getAbsolutePath());
        }

        @Bean
        public File filesystemRoot() {
            File baseDir = new File(System.getProperty("java.io.tmpdir"));
            File filesystemRoot = new File(baseDir, "spring-content-excluded-shortcut-links");
            if (!filesystemRoot.mkdirs() && !filesystemRoot.isDirectory()) {
                throw new IllegalStateException("Failed to create " + filesystemRoot);
            }
            return filesystemRoot;
        }
    }

    @Nested
    @RestControllerIntegrationTest
    class ExcludedShortcutLinkTests {
        @Nested
        @RestControllerIntegrationTest
        @DisplayName("When GET shortcuts for all content properties are excluded and a non-JSON request is made")
        class GetShortcutsForAllContentPropertiesAreExcludedAndNonJsonRequestIsMade {
            @BeforeEach
            void setUp() {
                mvc = MockMvcBuilders.webAppContextSetup(context).build();

                testEntity = repo.save(new JsonMappedContentEntity());
                testEntity = repo.save(testEntity);
            }

            @Test
            void shouldReturnEntity() throws Exception {
                MockHttpServletResponse response = mvc
                    .perform(get(RestControllerItPaths.DATA_REST + "/jsonMappedContentEntities/" + testEntity.getId())
                        .accept(MediaType.ALL_VALUE))
                    .andExpect(status().isOk())
                    .andReturn().getResponse();

                RepresentationFactory representationFactory = new StandardRepresentationFactory();
                ReadableRepresentation halResponse = representationFactory
                    .readRepresentation(RestTestMediaTypes.APPLICATION_HAL_JSON_VALUE,
                        new StringReader(response.getContentAsString()));
                assertThat(halResponse.getLinks().size()).isGreaterThan(2);
                assertThat(halResponse.getLinksByRel("content")).isNotNull();
            }
        }
    }
}
