package internal.org.springframework.content.rest.it.cache.control;

import internal.org.springframework.content.rest.support.UuidSingleContentEntity;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.content.fs.store.FileSystemContentStore;
import org.springframework.content.rest.StoreRestResource;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.io.ByteArrayInputStream;
import java.util.UUID;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = Application.class, webEnvironment = WebEnvironment.RANDOM_PORT)
@ExtendWith(SpringExtension.class)
@Transactional
public class CacheControlIT {

    @Autowired
    private CacheControlRepository repo;
    @Autowired
    private CacheControlStore store;
    @Autowired
    private WebApplicationContext webApplicationContext;

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.webAppContextSetup(webApplicationContext);
    }

    @Test
    void givenPatternMatchesItShouldApplyConfiguredCacheSettings() {
        UuidSingleContentEntity entity = new UuidSingleContentEntity();
        entity = repo.save(entity);
        entity = store.setContent(entity, new ByteArrayInputStream("some content".getBytes()));
        entity.setMimeType(MediaType.TEXT_PLAIN_VALUE);
        entity = repo.save(entity);
        assertThat(entity.getContentId()).isNotNull();

        given()
            .accept(MediaType.TEXT_PLAIN_VALUE)
            .when()
            .get("/uuidSingleContentEntities/" + entity.getId() + "/content")
            .then()
            .statusCode(200)
            .header("Cache-Control", "max-age=60");
    }

    @Test
    void givenPatternDoesntMatchItShouldNotApplyConfiguredCacheSettings() {
        UuidSingleContentEntity entity = new UuidSingleContentEntity();
        entity = repo.save(entity);
        entity = store.setContent(entity, new ByteArrayInputStream("some content".getBytes()));
        entity.setMimeType(MediaType.TEXT_PLAIN_VALUE);
        entity = repo.save(entity);
        assertThat(entity.getContentId()).isNotNull();

        given()
            .accept("application/hal+json")
            .when()
            .get("/uuidSingleContentEntities/" + entity.getId())
            .then()
            .statusCode(200)
            .header("Cache-Control", "no-cache, no-store, max-age=0, must-revalidate");
    }

    @RepositoryRestResource(path = "uuidSingleContentEntities")
    public interface CacheControlRepository extends CrudRepository<UuidSingleContentEntity, Long> {
    }

    @StoreRestResource(path = "uuidSingleContentEntities")
    interface CacheControlStore extends FileSystemContentStore<UuidSingleContentEntity, UUID> {
    }
}
