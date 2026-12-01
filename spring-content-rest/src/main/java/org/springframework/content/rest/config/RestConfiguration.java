package org.springframework.content.rest.config;

import internal.org.springframework.content.commons.store.service.StoresImpl;
import internal.org.springframework.content.rest.controllers.ResourceHandlerMethodArgumentResolver;
import internal.org.springframework.content.rest.controllers.resolvers.DefaultEntityResolver;
import internal.org.springframework.content.rest.controllers.resolvers.EntityResolvers;
import internal.org.springframework.content.rest.controllers.resolvers.RevisionEntityResolver;
import internal.org.springframework.content.rest.mappingcontext.ContentPropertyToExportedContext;
import internal.org.springframework.content.rest.mappingcontext.ContentPropertyToLinkRelMappingContext;
import internal.org.springframework.content.rest.mappingcontext.ContentPropertyToRequestMappingContext;
import internal.org.springframework.content.rest.mappings.ContentHandlerMapping;
import internal.org.springframework.content.rest.mappings.StoreByteRangeHttpRequestHandler;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.mappingcontext.MappingContext;
import org.springframework.content.commons.store.SetContentParams.ContentDisposition;
import org.springframework.content.commons.store.UnsetContentParams.Disposition;
import org.springframework.content.commons.storeservice.StoreResolver;
import org.springframework.content.commons.storeservice.Stores;
import org.springframework.content.rest.config.StoreCacheControlInterceptor.StoreCacheControlConfigurer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.converter.ConverterRegistry;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.core.io.Resource;
import org.springframework.data.repository.support.DefaultRepositoryInvokerFactory;
import org.springframework.data.repository.support.Repositories;
import org.springframework.data.repository.support.RepositoryInvokerFactory;
import org.springframework.data.web.ProxyingHandlerMethodArgumentResolver;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import internal.org.springframework.content.rest.utils.StoreUtils;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.InputStream;
import java.io.Serial;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@ComponentScan("internal.org.springframework.content.rest.controllers, org.springframework.data.rest.extensions, org.springframework.data.rest.versioning")
public class RestConfiguration implements InitializingBean {

    private static final URI NO_URI = URI.create("");
    public static final boolean OVERWRITE_EXISTING_CONTENT_DEFAULT = true;
    public static final ContentDisposition SET_CONTENT_CONTENT_DISPOSITION_DEFAULT = ContentDisposition.Overwrite;
    public static final Disposition UNSET_CONTENT_CONTENT_DISPOSITION_DEFAULT = Disposition.Remove;
    public static final boolean FULLY_QUALIFIED_DEFAULTS_DEFAULT = true;
    public static final boolean SHORTCUT_LINKS_DEFAULT = true;
    @Autowired
    private ApplicationContext context;

    @Autowired
    private ObjectProvider<ContentRestConfigurer> configurerProvider;

    private URI baseUri = NO_URI;
    private final StoreCorsRegistry corsRegistry;
    private boolean fullyQualifiedLinks = FULLY_QUALIFIED_DEFAULTS_DEFAULT;
    private boolean shortcutLinks = SHORTCUT_LINKS_DEFAULT;
    private boolean overwriteExistingContent = OVERWRITE_EXISTING_CONTENT_DEFAULT;
    private ContentDisposition setContentDisposition = SET_CONTENT_CONTENT_DISPOSITION_DEFAULT;
    private Disposition unsetContentDisposition = UNSET_CONTENT_CONTENT_DISPOSITION_DEFAULT;
    private final ConverterRegistry converters = new DefaultConversionService();

    private final Map<Class<?>, DomainTypeConfig> domainTypeConfigMap = new HashMap<>();
    private final Exclusions shortcutExclusions = new Exclusions();

    private StoreCacheControlInterceptor storeHandlerInterceptor;
    private StoresImpl stores;

    private boolean contentRestConfigurersApplied;

    public RestConfiguration() {
        this.corsRegistry = new StoreCorsRegistry();
    }

    public URI getBaseUri() {
        return baseUri;
    }

    public void setBaseUri(URI baseUri) {
        Assert.notNull(baseUri, "baseUri must not be null");
        if (!StringUtils.hasText(baseUri.toString())) {
            this.baseUri = NO_URI;
            return;
        }
        this.baseUri = URI.create(StoreUtils.contentBaseUriPath(baseUri));
    }

    public boolean fullyQualifiedLinks() {
        return fullyQualifiedLinks;
    }

    public void setFullyQualifiedLinks(boolean fullyQualifiedLinks) {
        this.fullyQualifiedLinks = fullyQualifiedLinks;
    }

    public boolean shortcutLinks() {
        return shortcutLinks;
    }

    public void setShortcutLinks(boolean shortcutLinks) {
        this.shortcutLinks = shortcutLinks;
    }

    public boolean overwriteExistingContent() {
        return this.overwriteExistingContent;
    }

    public void setOverwriteExistingContent(boolean overwriteExistingContent) {
        this.overwriteExistingContent = overwriteExistingContent;
    }

    public ContentDisposition getSetContentDisposition() {
        return setContentDisposition;
    }

    public void setSetContentDisposition(ContentDisposition setContentDisposition) {
        this.setContentDisposition = setContentDisposition;
    }

    public Disposition getUnsetContentDisposition() {
        return unsetContentDisposition;
    }

    public void setUnsetContentDisposition(Disposition unsetContentDisposition) {
        this.unsetContentDisposition = unsetContentDisposition;
    }

    public StoreCorsRegistry getCorsRegistry() {
        return corsRegistry;
    }

    public StoreCacheControlInterceptor getStoreHandlerInterceptor() {
        if (this.storeHandlerInterceptor == null) {
            this.storeHandlerInterceptor = new StoreCacheControlInterceptor();
        }
        return this.storeHandlerInterceptor;
    }

    public Stores getStores() {
        if (this.stores == null) {
            this.stores = new StoresImpl(context);
        }
        return stores;
    }

    public void addStoreResolver(String name, StoreResolver resolver) {
        this.getStores().addStoreResolver(name, resolver);
    }

    public StoreCacheControlConfigurer cacheControl() {
        return this.getStoreHandlerInterceptor().configurer();
    }

    public DomainTypeConfig forDomainType(Class<?> type) {
        return domainTypeConfigMap.computeIfAbsent(type, key -> new DomainTypeConfig());
    }

    public Exclusions shortcutExclusions() {
        return this.shortcutExclusions;
    }

    public ConverterRegistry converters() {
        return converters;
    }

    @Bean
    Stores stores() {
        if (this.stores == null) {
            this.stores = new StoresImpl(context);
        }
        return this.stores;
    }

    @Bean
    StoreCacheControlInterceptor storeHandlerInterceptor() {
        return this.getStoreHandlerInterceptor();
    }

    @Bean
    MappingContext mappingContext() {
        return new MappingContext("/", ".");
    }

    @Bean
    ContentPropertyToRequestMappingContext exportedRequestMappingContext() {
        return new ContentPropertyToRequestMappingContext();
    }

    @Bean
    ContentPropertyToExportedContext exportedContentPropertyContext() {
        return new ContentPropertyToExportedContext();
    }

    @Bean
    ContentPropertyToLinkRelMappingContext linkRelMappingContext() {
        return new ContentPropertyToLinkRelMappingContext();
    }

    @Bean
    RequestMappingHandlerMapping contentHandlerMapping(Stores stores, EntityResolvers entityResolvers, ContentPropertyToRequestMappingContext exportedRequestMappingContext) {
        applyContentRestConfigurers();
        ContentHandlerMapping mapping = new ContentHandlerMapping(stores, entityResolvers, exportedRequestMappingContext, this);
        mapping.setCorsConfigurations(this.getCorsRegistry().getCorsConfigurations());
        mapping.setInterceptors(this.getStoreHandlerInterceptor());
        return mapping;
    }

    @Bean
    StoreByteRangeHttpRequestHandler byteRangeRestRequestHandler() {
        StoreByteRangeHttpRequestHandler handler = new StoreByteRangeHttpRequestHandler();

        // implemented by StoreRestController
        handler.setUseLastModified(false);

        return handler;
    }

    @Bean
    EntityResolvers entityResolvers(ApplicationContext context, Stores stores, MappingContext mappingContext) {

        Repositories repositories;
        try {
            repositories = context.getBean(Repositories.class);
        } catch (NoSuchBeanDefinitionException e) {
            repositories = new Repositories(context);
        }

        EntityResolvers entityResolvers = new EntityResolvers();
        entityResolvers.add(new DefaultEntityResolver(context, repositories, stores, (ConversionService) converters(), "/{repository}/{id}", mappingContext));
        entityResolvers.add(new DefaultEntityResolver(context, repositories, stores, (ConversionService) converters(), "/{repository}/{id}/**", mappingContext));
        entityResolvers.add(new RevisionEntityResolver(repositories, stores, "/{repository}/{id}/revisions/{revisionId}", mappingContext));
        entityResolvers.add(new RevisionEntityResolver(repositories, stores, "/{repository}/{id}/revisions/{revisionId}/**", mappingContext));
        return entityResolvers;
    }

    @Override
    public void afterPropertiesSet() {
        applyContentRestConfigurers();
        if (this.stores == null) {
            this.stores = new StoresImpl(context);
        }
    }

    /**
     * Applies registered {@link ContentRestConfigurer} callbacks before content REST mappings are used.
     *
     * @since 4.1.0
     */
    public void ensureContentRestConfigured() {
        applyContentRestConfigurers();
    }

    private void applyContentRestConfigurers() {
        if (contentRestConfigurersApplied) {
            return;
        }
        configurerProvider.forEach(configurer -> configurer.configure(this));
        this.getStoreHandlerInterceptor().setBaseUri(baseUri);
        contentRestConfigurersApplied = true;
    }

    public interface Resolver<S, C> {
        boolean resolve(S subject, C context);
    }

    @Configuration
    public static class WebConfig implements WebMvcConfigurer, InitializingBean {

        @Autowired
        private RestConfiguration config;

        @Autowired
        private ApplicationContext context;

        @Autowired(required = false)
        private Repositories repositories;

        @Autowired(required = false)
        private RepositoryInvokerFactory repoInvokerFactory;

        @Autowired
        private StoreByteRangeHttpRequestHandler byteRangeRestRequestHandler;

        @Autowired
        private Stores stores;

        @Autowired
        private EntityResolvers entityResolvers;

        @Autowired
        private ContentPropertyToRequestMappingContext requestMappingContext;

        @Autowired
        private MappingContext mappingContext;

        @Override
        public void addArgumentResolvers(@NonNull List<HandlerMethodArgumentResolver> argumentResolvers) {
            ResourceHandlerMethodArgumentResolver resourceResolver =
                new ResourceHandlerMethodArgumentResolver(config, stores, requestMappingContext, mappingContext, entityResolvers);

            int index = -1;
            for (int i = 0; i < argumentResolvers.size(); i++) {
                if (argumentResolvers.get(i) instanceof ProxyingHandlerMethodArgumentResolver) {
                    index = i;
                    break;
                }
            }

            if (index != -1) {
                argumentResolvers.add(index, resourceResolver);
            } else {
                argumentResolvers.add(resourceResolver);
            }
        }

        @Override
        public void afterPropertiesSet() {

            if (repositories == null) {
                repositories = new Repositories(context);
            }

            if (repoInvokerFactory == null) {
                repoInvokerFactory = new DefaultRepositoryInvokerFactory(repositories);
            }
        }
    }

    public static class Exclusions extends HashMap<String, List<MediaType>> {

        @Serial
        private static final long serialVersionUID = 5499454344207867070L;

        public Exclusions exclude(String method, MediaType mediaType) {
            Assert.hasLength(method, "method must not be null or empty");

            List<MediaType> excludes = this.computeIfAbsent(method, k -> new ArrayList<>());
            excludes.add(mediaType);

            return this;
        }
    }

    public static class DomainTypeConfig {

        private Resolver<Method, HttpHeaders> setContentResolver =
            (method, headers) -> hasParameterType(method, InputStream.class);

        public Resolver<Method, HttpHeaders> getSetContentResolver() {
            return setContentResolver;
        }

        public void setContentResolver(Resolver<Method, HttpHeaders> resolver) {
            this.setContentResolver = resolver;
        }

        public void putAndPostPreferResource() {
            setContentResolver((method, headers) -> hasParameterType(method, Resource.class));
        }

        private static boolean hasParameterType(Method method, Class<?> type) {
            for (Class<?> paramType : method.getParameterTypes()) {
                if (type.equals(paramType)) {
                    return true;
                }
            }
            return false;
        }
    }
}
