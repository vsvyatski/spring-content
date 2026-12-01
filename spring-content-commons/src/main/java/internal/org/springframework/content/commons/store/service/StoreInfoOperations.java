package internal.org.springframework.content.commons.store.service;

import org.springframework.content.commons.property.PropertyPath;
import org.springframework.content.commons.store.AssociativeStore;
import org.springframework.content.commons.store.ContentStore;
import org.springframework.content.commons.store.GetResourceParams;
import org.springframework.content.commons.store.Store;
import org.springframework.content.commons.storeservice.StoreInfo;
import org.springframework.core.io.Resource;

import java.io.Serializable;

/**
 * Typed {@link StoreInfo#getImplementation(Class)} access and common store operations.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public final class StoreInfoOperations {

    private StoreInfoOperations() {
    }

    public static Resource getResource(StoreInfo info, String resourceId) {
        return storeById(info).getResource(resourceId);
    }

    public static Resource getResource(StoreInfo info, Object entity, PropertyPath propertyPath, GetResourceParams params) {
        return associativeStore(info).getResource(entity, propertyPath, params);
    }

    public static void unassociateEntity(StoreInfo info, Object entity, PropertyPath propertyPath) {
        associativeStore(info).unassociate(entity, propertyPath);
    }

    @SuppressWarnings("unchecked")
    public static AssociativeStore<Object, Serializable> associativeStore(StoreInfo info) {
        return info.getImplementation(AssociativeStore.class);
    }

    @SuppressWarnings("unchecked")
    public static ContentStore<Object, Serializable> contentStore(StoreInfo info) {
        return info.getImplementation(ContentStore.class);
    }

    @SuppressWarnings("unchecked")
    private static Store<String> storeById(StoreInfo info) {
        return info.getImplementation(Store.class);
    }
}