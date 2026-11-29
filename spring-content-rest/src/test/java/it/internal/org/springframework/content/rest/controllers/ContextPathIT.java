package it.internal.org.springframework.content.rest.controllers;

import it.internal.org.springframework.content.rest.controllers.support.RestControllerIntegrationTest;
import internal.org.springframework.content.rest.support.JsonMappedContentEntity;
import internal.org.springframework.content.rest.support.JsonMappedContentEntityRepository;
import internal.org.springframework.content.rest.support.JsonMappedContentEntityStore;
import internal.org.springframework.content.rest.support.StoreConfig;
import it.internal.org.springframework.content.rest.controllers.support.ContentTests;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPaths;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPropertySource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.rest.config.HypermediaConfiguration;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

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
public class ContextPathIT {

    @Autowired
    private JsonMappedContentEntityRepository repo3;

    @Autowired
    private JsonMappedContentEntityStore store3;

    @Autowired
    private WebApplicationContext context;

    @Nested
    @RestControllerIntegrationTest
    class ContextPathContentTests {
        @Nested
        @RestControllerIntegrationTest
        @DisplayName("Given an entity is the subject of a repository and storage")
        class EntityIsSubjectOfRepositoryAndStorage {
            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given the repository and storage are exported to the same URI")
            class RepositoryAndStorageAreExportedToSameURIContent extends ContentTests {
                @BeforeEach
                void setUp() {
                    MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    JsonMappedContentEntity testEntity3 = repo3.save(new JsonMappedContentEntity());
                    testEntity3.name = "tests";
                    testEntity3 = repo3.save(testEntity3);
                    this.setMvc(mvc);
                    this.setContextPath("/contextPath");
                    this.setUrl("/contextPath" + RestControllerItPaths.CONTENT_API + "/jsonMappedContentEntities/" + testEntity3.getId() + "/content");
                    this.setEntity(testEntity3);
                    this.setRepository(repo3);
                    this.setStore(store3);
                }
            }
        }
    }
}
