package internal.org.springframework.content.rest.scoped.http405;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.springframework.content.commons.annotations.MimeType;
import org.springframework.content.test.support.UuidSingleContentFields;

/**
 * HTTP 405 REST tests when store content methods are not exported. Same shape as
 * {@link org.springframework.content.test.support.jpa.fixture.SingleContentJpaLongIdUuidMimeEntity} but not a subclass of
 * that concrete {@link Entity} (avoids invalid H2 DTYPE on single-table inheritance).
 *
 * @author Vladimir Svyatski
 */
@Entity
public class UnexportedStoreMethodsEntity extends UuidSingleContentFields {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @MimeType
    private String mimeType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
}
