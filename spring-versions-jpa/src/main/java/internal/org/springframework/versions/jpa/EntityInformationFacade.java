package internal.org.springframework.versions.jpa;

import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.support.JpaEntityInformationSupport;
import org.springframework.data.repository.core.EntityInformation;

public class EntityInformationFacade {
    public <T> EntityInformation<T, ?> getEntityInformation(Class<T> entityClass, EntityManager em) {
        return JpaEntityInformationSupport.getEntityInformation(entityClass, em);
    }
}
