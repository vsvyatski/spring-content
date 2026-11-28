package internal.org.springframework.content.rest.controllers.resolvers;

import internal.org.springframework.content.rest.io.AssociatedStoreResourceImpl;
import internal.org.springframework.content.commons.store.service.StoreInfoOperations;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.property.PropertyPath;
import org.springframework.content.commons.store.GetResourceParams;
import org.springframework.content.commons.storeservice.StoreInfo;
import org.springframework.core.io.Resource;
import org.springframework.web.context.request.NativeWebRequest;

public class StoreResourceResolver implements ResourceResolver {

    private final MappingContext mappingContext;

    public StoreResourceResolver(MappingContext mappingContext) {
        this.mappingContext = mappingContext;
    }

    @Override
    public String getMapping() {
        return "/{repository}/{id}";
    }

    @Override
    public Resource resolve(NativeWebRequest nativeWebRequest, StoreInfo info, Object domainObj, PropertyPath property) {
        GetResourceParams params = new GetResourceParams(nativeWebRequest.getHeader("Range"));
        Resource r = StoreInfoOperations.getResource(info, domainObj, property, params);
        return new AssociatedStoreResourceImpl<>(info, domainObj, property, mappingContext.getContentProperty(domainObj.getClass(), property.name()), r);
    }
}
