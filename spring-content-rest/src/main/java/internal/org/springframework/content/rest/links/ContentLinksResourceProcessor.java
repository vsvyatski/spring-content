package internal.org.springframework.content.rest.links;

import internal.org.springframework.content.rest.mappingcontext.ContentPropertyToLinkRelMappingContext;
import internal.org.springframework.content.rest.mappingcontext.ContentPropertyToRequestMappingContext;
import internal.org.springframework.content.rest.utils.StoreUtils;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;
import org.springframework.content.commons.mappingcontext.ContentProperty;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.AssociativeStore;
import org.springframework.content.commons.storeservice.StoreInfo;
import org.springframework.content.commons.storeservice.Stores;
import org.springframework.content.commons.utils.DomainObjectUtils;
import org.springframework.content.rest.StoreRestResource;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.projection.TargetAware;
import org.springframework.data.rest.webmvc.BaseUri;
import org.springframework.data.rest.webmvc.PersistentEntityResource;
import org.springframework.hateoas.Affordance;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.LinkBuilder;
import org.springframework.hateoas.server.RepresentationModelProcessor;
import org.springframework.hateoas.server.core.LinkBuilderSupport;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponents;

import java.net.URI;
import java.util.List;
import java.util.Map;

import static java.lang.String.format;

/**
 * Adds content and content collection links to Spring Data REST Entity Resources.
 *
 * @author warrep
 * @author Vladimir Svyatski
 */
@NullMarked
public class ContentLinksResourceProcessor implements RepresentationModelProcessor<PersistentEntityResource> {

    private final ContentPropertyToRequestMappingContext requestMappingContext;
    private final ContentPropertyToLinkRelMappingContext linkRelMappingContext;

    private final Stores stores;
    private final RestConfiguration config;
    private final MappingContext mappingContext;

    public ContentLinksResourceProcessor(Stores stores, RestConfiguration config, MappingContext mappingContext, ContentPropertyToRequestMappingContext requestMappingContext, ContentPropertyToLinkRelMappingContext linkRelMappingContext) {
        this.stores = stores;
        this.config = config;
        this.mappingContext = mappingContext;
        this.requestMappingContext = requestMappingContext;
        this.linkRelMappingContext = linkRelMappingContext;
    }

    RestConfiguration getRestConfiguration() {
        return config;
    }

    @Override
    public PersistentEntityResource process(final PersistentEntityResource resource) {
        Object object = resource.getContent();
        if (isProjection(object)) {
            object = getProjectionTarget(object);
        }

        Object entityId = DomainObjectUtils.getId(object);
        if (entityId == null) {
            // If there is no entity ID, we can't have content links (because they reference the entity ID)
            return resource;
        }

        Class<?> persistentEntityType = resource.getPersistentEntity().getType();
        StoreInfo store = stores.getStore(AssociativeStore.class, Stores.withDomainClass(persistentEntityType));
        if (store == null) {
            // If there is no store, this PersistentEntityResource can't have content links
            return resource;
        }

        Map<String, ContentProperty> contentProperties = mappingContext.getContentPropertyMap(persistentEntityType);

        if (contentProperties.size() == 1 && config.shortcutLinks() && !config.fullyQualifiedLinks()) {
            // for compatibility with v0.x.0 versions
            addLink(resource, originalLink(config.getBaseUri(), store, entityId));

            addLink(resource, shortcutLink(config.getBaseUri(), store, entityId, StringUtils
                .uncapitalize(StoreUtils.getSimpleName(store))));
        } else {
            for (Map.Entry<String, ContentProperty> contentProperty : contentProperties.entrySet()) {
                resource.add(fullyQualifiedLink(config.getBaseUri(), store, entityId, contentProperty));
            }
        }

        return resource;
    }

    private void addLink(PersistentEntityResource resource, Link l) {
        if (resource.hasLink(l.getRel())) {
            for (Link existingLink : resource.getLinks(l.getRel())) {
                if (existingLink.getHref().equals(l.getHref())) {
                    return;
                }
            }
        }

        resource.add(l);
    }

    private String propertyLinkRel(StoreInfo storeInfo, Map.Entry<String, ContentProperty> contentProperty) {
        String uriPath = contentProperty.getKey();
        Map<String, String> linkRelMappings = this.linkRelMappingContext.getMappings(storeInfo.getDomainObjectClass());
        String linkRel = linkRelMappings.get(uriPath);
        if (!StringUtils.hasLength(linkRel)) {
            linkRel = uriPath;
        }

        Class<?> storeIface = storeInfo.getInterface();
        StoreRestResource exportSpec = storeIface.getAnnotation(StoreRestResource.class);
        if (exportSpec != null && StringUtils.hasLength(exportSpec.linkRel())) {
            linkRel = exportSpec.linkRel() + "/" + linkRel;
        }

        return linkRel;
    }

    private String entityRel(StoreInfo storeInfo, String defaultLinkRel) {
        String entityLinkRel = defaultLinkRel;
        Class<?> storeIface = storeInfo.getInterface();
        StoreRestResource exportSpec = storeIface.getAnnotation(StoreRestResource.class);
        if (exportSpec != null && StringUtils.hasLength(exportSpec.linkRel())) {
            entityLinkRel = exportSpec.linkRel();
        }
        return entityLinkRel;
    }

    private Link originalLink(URI baseUri, StoreInfo store, Object id) {
        return shortcutLink(baseUri, store, id, StoreUtils.storePath(store));
    }

    private Link shortcutLink(URI baseUri, StoreInfo store, Object id, String defaultLinkRel) {
        LinkBuilder builder = StoreLinkBuilder.linkTo(new BaseUri(baseUri), store).slash(id);
        return builder.withRel(entityRel(store, defaultLinkRel));
    }

    private Link fullyQualifiedLink(URI baseUri, StoreInfo store, Object id, Map.Entry<String, ContentProperty> contentPropertyEntry) {
        Assert.notNull(id, "id must not be null");

        LinkBuilder builder = StoreLinkBuilder.linkTo(new BaseUri(baseUri), store).slash(id);

        String requestMapping = requestMappingContext.getMappings(store.getDomainObjectClass()).get(contentPropertyEntry.getKey());
        if (StringUtils.hasText(requestMapping)) {
            builder = builder.slash(requestMapping);
        } else {
            builder = builder.slash(contentPropertyEntry.getKey());
        }

        return builder.withRel(propertyLinkRel(store, contentPropertyEntry));
    }

    private Object getProjectionTarget(Object object) {
        return ((TargetAware) object).getTarget();
    }

    private boolean isProjection(Object object) {
        return AopUtils.isAopProxy(object);
    }

    @NullMarked
    public static class StoreLinkBuilder extends LinkBuilderSupport<StoreLinkBuilder> {

        public StoreLinkBuilder(BaseUri baseUri, @Nullable StoreInfo store) {
            super(baseUri.getUriComponentsBuilder().path(storePath(store)).build());
        }

        public static StoreLinkBuilder linkTo(BaseUri baseUri, StoreInfo store) {
            return new StoreLinkBuilder(baseUri, store);
        }

        private static String storePath(@Nullable StoreInfo store) {
            if (store == null) {
                return "";
            }

            return format("/%s", StoreUtils.storePath(store));
        }

        @Override
        protected StoreLinkBuilder getThis() {
            return this;
        }

        @Override
        protected StoreLinkBuilder createNewInstance(UriComponents components, List<Affordance> affordances) {
            return new StoreLinkBuilder(new BaseUri(components.toUriString()), null);
        }
    }
}
