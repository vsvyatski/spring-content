package internal.org.springframework.content.rest.controllers.resolvers;

import internal.org.springframework.content.rest.controllers.ResourceNotFoundException;
import internal.org.springframework.content.rest.utils.StoreUtils;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.property.PropertyPath;
import org.springframework.content.commons.store.Store;
import org.springframework.content.commons.storeservice.StoreInfo;
import org.springframework.content.commons.storeservice.Stores;
import org.springframework.data.history.Revision;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.support.Repositories;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

import static java.lang.String.format;

public class RevisionEntityResolver implements EntityResolver {

    private final Repositories repositories;
    private final Stores stores;
    private final String mapping;
    private final MappingContext mappingContext;

    public RevisionEntityResolver(Repositories repositories, Stores stores, String mapping, MappingContext mappingContext) {
        this.repositories = repositories;
        this.stores = stores;
        this.mapping = mapping;
        this.mappingContext = mappingContext;
    }

    @Override
    public String getMapping() {
        return this.mapping;
    }

    @Override
    public EntityResolution resolve(String pathInfo) {

        AntPathMatcher matcher = new AntPathMatcher();
        Map<String, String> variables = matcher.extractUriTemplateVariables(this.mapping, pathInfo);
        String repository = variables.get("repository");
        String id = variables.get("id");
        String revisionId = variables.get("revisionId");

        Method findRevisionMethod = ReflectionUtils.findMethod(RevisionRepository.class, "findRevision", Object.class, Number.class);
        Assert.state(findRevisionMethod != null, "findRevision method cannot be null");

        String[] pathSegments = pathInfo.split("/");
        String store = pathSegments[1];

        StoreInfo info = this.stores.getStore(Store.class, StoreUtils.withStorePath(store));
        if (info == null) {
            throw new IllegalArgumentException(String.format("Store for path %s not found", store));
        }

        Optional<Object> repo = repositories.getRepositoryFor(info.getDomainObjectClass());
        repo.orElseThrow(() -> new IllegalStateException(format("Unable to find repository '%s'", repository)));

        Optional<Revision<?, ?>> revision = findRevision(findRevisionMethod, repo.get(), Long.parseLong(id), Integer.parseInt(revisionId));
        if (revision.isEmpty()) {
            throw new ResourceNotFoundException();
        }
        Object domainObj = revision.get().getEntity();

        String propertyPath = matcher.extractPathWithinPattern(this.mapping, pathInfo);
        return new EntityResolution(domainObj, PropertyPath.from(propertyPath));
    }

    @Override
    public boolean hasPropertyFor(String pathInfo) {

        AntPathMatcher matcher = new AntPathMatcher();
        String[] pathSegments = pathInfo.split("/");
        String store = pathSegments[1];

        StoreInfo info = this.stores.getStore(Store.class, StoreUtils.withStorePath(store));
        if (info == null) {
            throw new IllegalArgumentException(String.format("Store for path %s not found", store));
        }

        String propertyPath = matcher.extractPathWithinPattern(this.mapping, pathInfo);
        return mappingContext.getContentProperty(info.getDomainObjectClass(), propertyPath) != null;
    }

    @SuppressWarnings("unchecked")
    private static Optional<Revision<?, ?>> findRevision(Method findRevisionMethod, Object repository, long entityId, int revisionNumber) {
        Object result = ReflectionUtils.invokeMethod(findRevisionMethod, repository, entityId, revisionNumber);
        if (result == null) {
            return Optional.empty();
        }
        return (Optional<Revision<?, ?>>) result;
    }
}
