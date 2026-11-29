package it.rest.embedded.id;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.hateoas.autoconfigure.HypermediaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.content.commons.annotations.ContentId;
import org.springframework.content.commons.annotations.ContentLength;
import org.springframework.content.commons.annotations.MimeType;
import org.springframework.content.fs.store.FileSystemContentStore;
import org.springframework.content.rest.StoreRestResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.ByteArrayInputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = Application.class, webEnvironment = WebEnvironment.RANDOM_PORT)
@EnableAutoConfiguration(exclude = HypermediaAutoConfiguration.class)
@ExtendWith(SpringExtension.class)
public class EmbeddedIdTest {

    @Autowired
    private TestEntityRepository repo;

    @Autowired
    private TestEntityContentStore store;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @RepositoryRestResource(path = "uuidSingleContentEntities")
    public interface TestEntityRepository extends JpaRepository<TestEntity, TestEntityId> {
    }

    @StoreRestResource(path = "uuidSingleContentEntitiesContent")
    public interface TestEntityContentStore extends FileSystemContentStore<TestEntity, TestEntityId> {
    }

    @Entity
    public static class TestEntity {

        @EmbeddedId
        private TestEntityId id = new TestEntityId();

        @ContentId
        @Column(name = "content_id")
        private String contentId;

        @ContentLength
        @Column(name = "content_length")
        private long contentLength;

        @MimeType
        @Column(name = "mime_type")
        private String mimeType = MediaType.TEXT_PLAIN_VALUE;

        public TestEntityId getId() {
            return id;
        }

        public void setId(TestEntityId id) {
            this.id = id;
        }

        public String getContentId() {
            return contentId;
        }

        public void setContentId(String contentId) {
            this.contentId = contentId;
        }

        @SuppressWarnings("unused")
        public long getContentLength() {
            return contentLength;
        }

        @SuppressWarnings("unused")
        public void setContentLength(long contentLength) {
            this.contentLength = contentLength;
        }

        public String getMimeType() {
            return mimeType;
        }

        public void setMimeType(String mimeType) {
            this.mimeType = mimeType;
        }

        @Override
        public String toString() {
            return "TestEntity(id=" + id + ", contentId=" + contentId + ", contentLength=" + contentLength + ", mimeType=" + mimeType + ")";
        }
    }

    @Embeddable
    public static class TestEntityId implements Serializable {

        @Serial
        private static final long serialVersionUID = -1710555467685181030L;

        private final String first;

        private final String last;

        TestEntityId() {
            this.first = UUID.randomUUID().toString();
            this.last = UUID.randomUUID().toString();
        }

        public TestEntityId(String mediumId, String fileId) {
            this.first = mediumId;
            this.last = fileId;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            TestEntityId that = (TestEntityId) object;
            return java.util.Objects.equals(first, that.first) && java.util.Objects.equals(last, that.last);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(first, last);
        }

        @Override
        public String toString() {
            return first + "_" + last;
        }
    }

    @Nested
    class EmbeddedIdCases {
        @BeforeEach
        void setUp() {
            mvc = MockMvcBuilders.webAppContextSetup(context).build();
        }

        @Test
        void shouldHaveContentHandlerMappingBean() throws Exception {
            String content = "this is some content";

            TestEntity entity = repo.save(new TestEntity());
            entity = store.setContent(entity, new ByteArrayInputStream(content.getBytes()));
            entity = repo.save(entity);

            MockHttpServletResponse response =
                mvc.perform(get("/uuidSingleContentEntitiesContent/" + entity.getId() + "/content")
                        .accept(MediaType.TEXT_PLAIN_VALUE)).andExpect(status().isOk()).andReturn().getResponse();

            assertThat(response).isNotNull();
            assertThat(response.getContentAsString()).isEqualTo(content);
        }
    }
}
