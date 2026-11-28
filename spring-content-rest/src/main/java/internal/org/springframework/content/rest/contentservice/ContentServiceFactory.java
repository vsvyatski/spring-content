package internal.org.springframework.content.rest.contentservice;

import internal.org.springframework.content.rest.io.AssociatedStoreResources;
import internal.org.springframework.content.rest.io.StoreResource;
import internal.org.springframework.content.rest.mappingcontext.ContentPropertyToExportedContext;
import internal.org.springframework.content.rest.mappings.StoreByteRangeHttpRequestHandler;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.AssociativeStore;
import org.springframework.content.commons.store.ContentStore;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.repository.support.RepositoryInvokerFactory;

public class ContentServiceFactory {

    private final RestConfiguration config;
    private final RepositoryInvokerFactory repoInvokerFactory;
    private final ContentPropertyToExportedContext exportContext;
    private final StoreByteRangeHttpRequestHandler byteRangeRestRequestHandler;
    private final MappingContext mappingContext;

    public ContentServiceFactory(RestConfiguration config, RepositoryInvokerFactory repoInvokerFactory, MappingContext mappingContext, ContentPropertyToExportedContext exportContext, StoreByteRangeHttpRequestHandler byteRangeRestRequestHandler) {
        this.config = config;
        this.repoInvokerFactory = repoInvokerFactory;
        this.mappingContext = mappingContext;
        this.exportContext = exportContext;
        this.byteRangeRestRequestHandler = byteRangeRestRequestHandler;
    }

    public ContentService getContentService(StoreResource resource) {
        Class<?> storeInterface = resource.getStoreInfo().getInterface();

        if (ContentStore.class.isAssignableFrom(storeInterface)) {
            Object entity = AssociatedStoreResources.association(resource);
            return new ContentStoreContentService(config, repoInvokerFactory.getInvokerFor(entity.getClass()), mappingContext, exportContext, byteRangeRestRequestHandler);
        }
        if (AssociativeStore.class.isAssignableFrom(storeInterface)) {
            Object entity = AssociatedStoreResources.association(resource);
            return new AssociativeStoreContentService(repoInvokerFactory.getInvokerFor(entity.getClass()), byteRangeRestRequestHandler);
        }
        return new StoreContentService(byteRangeRestRequestHandler);
    }
}

