package internal.org.springframework.content.rest.controllers;

import internal.org.springframework.content.commons.store.service.StoreInfoOperations;
import internal.org.springframework.content.rest.controllers.resolvers.AssociativeStoreResourceResolver;
import internal.org.springframework.content.rest.controllers.resolvers.EntityResolution;
import internal.org.springframework.content.rest.controllers.resolvers.EntityResolvers;
import internal.org.springframework.content.rest.controllers.resolvers.ResourceResolver;
import internal.org.springframework.content.rest.controllers.resolvers.StoreResourceResolver;
import internal.org.springframework.content.rest.io.StoreResourceImpl;
import internal.org.springframework.content.rest.mappingcontext.ContentPropertyRequest;
import internal.org.springframework.content.rest.mappingcontext.ContentPropertyToRequestMappingContext;
import internal.org.springframework.content.rest.utils.StoreUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.content.commons.mappingcontext.ContentProperty;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.AssociativeStore;
import org.springframework.content.commons.store.Store;
import org.springframework.content.commons.storeservice.StoreInfo;
import org.springframework.content.commons.storeservice.Stores;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.util.UrlPathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.lang.String.format;

public class ResourceHandlerMethodArgumentResolver implements HandlerMethodArgumentResolver {

    private final RestConfiguration config;
    private final Stores stores;
    private final ContentPropertyToRequestMappingContext requestMappingContext;
    private final MappingContext mappingContext;
    private final EntityResolvers entityResolvers;
    private final List<ResourceResolver> resolvers;

    public ResourceHandlerMethodArgumentResolver(RestConfiguration config, Stores stores, ContentPropertyToRequestMappingContext requestMappingContext, MappingContext mappingContext, EntityResolvers entityResolvers) {
        this.config = config;
        this.stores = stores;
        this.requestMappingContext = requestMappingContext;
        this.mappingContext = mappingContext;
        this.entityResolvers = entityResolvers;
        this.resolvers = List.of(new StoreResourceResolver(mappingContext), new AssociativeStoreResourceResolver(mappingContext));
    }

    @Override
    public boolean supportsParameter(MethodParameter methodParameter) {
        return Resource.class.isAssignableFrom(methodParameter.getParameterType());
    }

    @Override
    public Object resolveArgument(@NonNull MethodParameter parameter, @Nullable ModelAndViewContainer mavContainer, NativeWebRequest webRequest, @Nullable WebDataBinderFactory binderFactory) {

        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            throw new IllegalStateException("Not an HTTP request");
        }

        String pathInfo = StoreUtils.storeLookupPath(new UrlPathHelper().getPathWithinApplication(request), config.getBaseUri());
        if (pathInfo == null) {
            return null;
        }

        String[] pathSegments = pathInfo.split("/");
        if (pathSegments.length < 2) {
            return null;
        }

        String store = pathSegments[1];

        StoreInfo info = stores.getStore(Store.class, StoreUtils.withStorePath(store));
        if (info == null) {
            throw new IllegalArgumentException(format("Store for path %s not found", store));
        }

        if (AssociativeStore.class.isAssignableFrom(info.getInterface())) {

            String resolvedContentPropertyPath = resolveExportedContentPropertyPath(info, pathInfo);
            String resolvedStoreLookupPath = pathSegments.length >= 4
                ? ContentPropertyRequest.from(pathSegments[1], pathSegments[2], resolvedContentPropertyPath).getRequestURI()
                : format("/%s/%s", pathSegments[1], pathSegments[2]);

            EntityResolution result = entityResolvers.resolve(resolvedStoreLookupPath);

            ResourceResolver matchedResolver = matchResourceResolver(resolvedStoreLookupPath);
            if (matchedResolver == null) {
                throw new IllegalArgumentException(format("No resource resolver for path %s", resolvedStoreLookupPath));
            }

            return matchedResolver.resolve(webRequest, info, result.entity(), result.property());
        }
        if (Store.class.isAssignableFrom(info.getInterface())) {
            return resolveStoreArgument(request, info);
        }

        throw new IllegalArgumentException();
    }

    protected Object resolveStoreArgument(HttpServletRequest request, StoreInfo info) {
        String requestPath = new UrlPathHelper().getPathWithinApplication(request);
        String storeLookupPath = StoreUtils.storeLookupPath(requestPath, config.getBaseUri());
        if (storeLookupPath == null) {
            throw new IllegalArgumentException(format(
                "Request path %s does not match content base URI %s",
                requestPath, StoreUtils.contentBaseUriPath(config.getBaseUri())));
        }
        String pathToUse = storeLookupPath.substring(StoreUtils.storePath(info).length() + 1);

        return new StoreResourceImpl(info, StoreInfoOperations.getResource(info, pathToUse));
    }

    private String resolveExportedContentPropertyPath(StoreInfo info, String storeLookupPath) {
        String rawPropertyPath = contentPropertySubPath(storeLookupPath);
        if (StringUtils.hasText(rawPropertyPath)) {
            return requestMappingContext.resolveContentPropertyPath(info.getDomainObjectClass(), rawPropertyPath);
        }
        Map<String, ContentProperty> properties = mappingContext.getContentPropertyMap(info.getDomainObjectClass());
        if (properties.size() != 1) {
            throw new IllegalArgumentException(format("Shortcut content path requires a single content property: %s", storeLookupPath));
        }
        String propertyPath = properties.keySet().iterator().next();
        Map<String, String> requestMappings = requestMappingContext.getMappings(info.getDomainObjectClass());
        String requestMapping = requestMappings.get(propertyPath);
        return StringUtils.hasText(requestMapping) ? requestMapping : propertyPath;
    }

    private static String contentPropertySubPath(String storeLookupPath) {
        String[] path = storeLookupPath.split("/");
        if (path.length < 3) {
            throw new IllegalStateException("invalid content property request");
        }
        if (path.length == 3) {
            return "";
        }
        return ContentPropertyRequest.from(storeLookupPath).contentPropertyPath();
    }

    @Nullable
    private ResourceResolver matchResourceResolver(String lookupPath) {
        AntPathMatcher matcher = new AntPathMatcher();
        Comparator<String> patternComparator = matcher.getPatternComparator(lookupPath);

        List<String> uriTemplates = new ArrayList<>();
        for (ResourceResolver resolver : resolvers) {
            if (matcher.match(resolver.getMapping(), lookupPath)) {
                uriTemplates.add(resolver.getMapping());
            }
        }

        if (uriTemplates.isEmpty()) {
            return null;
        }

        if (uriTemplates.size() > 1) {
            uriTemplates.sort(patternComparator);
        }

        String bestMatch = uriTemplates.get(0);

        ResourceResolver matchedResolver = null;
        for (ResourceResolver resolver : resolvers) {
            if (bestMatch.equals(resolver.getMapping())) {
                matchedResolver = resolver;
            }
        }

        return matchedResolver;
    }
}
