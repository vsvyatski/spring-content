package internal.org.springframework.content.rest.io;

import org.springframework.core.io.Resource;

import static java.lang.String.format;

public final class AssociatedStoreResources {

    private AssociatedStoreResources() {
    }

    public static AssociatedStoreResource<?> requireAssociated(Resource resource) {
        if (resource instanceof AssociatedStoreResource<?> associated) {
            return associated;
        }
        throw new IllegalArgumentException(format("Expected AssociatedStoreResource but got %s", resource.getClass().getName()));
    }

    public static Object association(StoreResource resource) {
        return requireAssociated(resource).getAssociation();
    }
}
