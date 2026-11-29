package it.internal.org.springframework.content.rest.controllers;

import internal.org.springframework.content.rest.support.*;
import it.internal.org.springframework.content.rest.controllers.support.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.rest.config.HypermediaConfiguration;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.content.test.support.TestSupportData;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.http.MediaType;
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

import static java.lang.String.format;

@WebAppConfiguration
@ContextConfiguration(classes = {
    StoreConfig.class, EntityConfig.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class, RestConfiguration.class, HypermediaConfiguration.class
})
@Transactional
@ActiveProfiles("store")
@RestControllerItPropertySource
@ExtendWith(SpringExtension.class)
@RestControllerIntegrationTest
public class BaseUriIT {

    // different exported URI
    @Autowired
    private UuidSingleContentEntityRepository repository;
    @Autowired
    private UuidSingleContentEntityStore contentStore;

    // same exported URI
    @Autowired
    private JsonMappedContentEntityRepository repo3;
    @Autowired
    private JsonMappedContentEntityStore store3;

    // same exported URI
    @Autowired
    private OneToOneLinkedContentEntityRepository repo4;
    @Autowired
    private OneToOneLinkedContentEntityStore store4;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    private UuidSingleContentEntity testEntity;
    private JsonMappedContentEntity testEntity3;
    private OneToOneLinkedContentEntity testEntity4;

    @Nested
    @RestControllerIntegrationTest
    class BaseUriScenarios {
        @Nested
        @RestControllerIntegrationTest
        @DisplayName("Given an entity is the subject of a repository and storage")
        class EntityIsSubjectOfRepositoryAndStorage {
            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given the repository and storage are exported to the same URI")
            class RepositoryAndStorageAreExportedToSameURIEntity extends BaseUriEntityTests {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    testEntity3 = repo3.save(new JsonMappedContentEntity());
                    testEntity3.name = "tests";
                    testEntity3 = repo3.save(testEntity3);
                    this.setMvc(mvc);
                    this.setUrl(RestControllerItPaths.DATA_REST + "/jsonMappedContentEntities/" + testEntity3.id);
                    this.setLinkHref(RestControllerItPaths.CONTENT_API + "/jsonMappedContentEntities/" + testEntity3.id + "/content");
                    this.setEntity(testEntity3);
                    this.setRepository(repo3);
                    this.setLinkRel("content");
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given the repository and storage are exported to the same URI")
            class RepositoryAndStorageAreExportedToSameURIContent extends BaseUriContentTests {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    testEntity3 = repo3.save(new JsonMappedContentEntity());
                    testEntity3.name = "tests";
                    testEntity3 = repo3.save(testEntity3);
                    this.setMvc(mvc);
                    this.setUrl(RestControllerItPaths.CONTENT_API + "/jsonMappedContentEntities/" + testEntity3.getId() + "/content");
                    this.setEntity(testEntity3);
                    this.setRepository(repo3);
                    this.setStore(store3);
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given the repository and storage are exported to different URIs")
            class RepositoryAndStorageAreExportedToDifferentURIsContent extends BaseUriContentTests {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    testEntity = repository.save(new UuidSingleContentEntity());
                    this.setMvc(mvc);
                    this.setUrl(RestControllerItPaths.CONTENT_API + "/uuidSingleContentEntitiesContent/" + testEntity.getId() + "/content");
                    this.setEntity(testEntity);
                    this.setRepository(repository);
                    this.setStore(contentStore);
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given the repository and storage are exported to different URIs")
            class RepositoryAndStorageAreExportedToDifferentURIsCors extends BaseUriCorsTests {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    testEntity = repository.save(new UuidSingleContentEntity());
                    this.setMvc(mvc);
                    this.setUrl(RestControllerItPaths.CONTENT_API + "/uuidSingleContentEntitiesContent/" + testEntity.getId() + "/content");
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given an entity with @Version")
            class EntityWithVersion extends BaseUriVersionTests {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    testEntity4 = repo4.save(new OneToOneLinkedContentEntity());
                    testEntity4 = store4.setContent(testEntity4, TestSupportData.sampleTextStream());
                    testEntity4.mimeType = MediaType.TEXT_PLAIN_VALUE;
                    testEntity4 = repo4.save(testEntity4);
                    String url = RestControllerItPaths.CONTENT_API + "/oneToOneLinkedContentEntities/" + testEntity4.getId() + "/content";
                    this.setEntity(testEntity4);
                    this.setMvc(mvc);
                    this.setUrl(url);
                    this.setCollectionUrl(RestControllerItPaths.DATA_REST + "/oneToOneLinkedContentEntities");
                    this.setContentLinkRel("content");
                    this.setRepo(repo4);
                    this.setStore(store4);
                    this.setEtag(format("\"%s\"", testEntity4.getVersion()));
                }
            }

            @Nested
            @RestControllerIntegrationTest
            @DisplayName("Given an entity with @LastModifiedDate")
            class EntityWithLastModifiedDate extends BaseUriLastModifiedDateTests {
                @BeforeEach
                void setUp() {
                    mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    String content = TestSupportData.SAMPLE_LAST_MODIFIED_DATE_PAYLOAD;
                    testEntity4 = repo4.save(new OneToOneLinkedContentEntity());
                    testEntity4 = store4.setContent(testEntity4, new ByteArrayInputStream(content.getBytes()));
                    testEntity4.mimeType = MediaType.TEXT_PLAIN_VALUE;
                    testEntity4 = repo4.save(testEntity4);
                    String url = RestControllerItPaths.CONTENT_API + "/oneToOneLinkedContentEntities/" + testEntity4.getId() + "/content";
                    this.setMvc(mvc);
                    this.setUrl(url);
                    this.setLastModifiedDate(testEntity4.getModifiedDate());
                    this.setEtag(testEntity4.getVersion().toString());
                    this.setContent(content);
                }
            }
        }
    }
}
