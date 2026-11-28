package internal.org.springframework.content.rest.utils;

import org.atteo.evo.inflector.English;
import org.springframework.content.commons.storeservice.StoreFilter;
import org.springframework.content.commons.storeservice.StoreInfo;
import org.springframework.content.rest.StoreRestResource;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.net.URI;

import static org.springframework.util.StringUtils.trimTrailingCharacter;

public final class StoreUtils {

    private StoreUtils() {
    }

    public static StoreFilter withStorePath(String storePath) {
        return new StoreFilter() {
            @Override
            public String name() {
                return storePath;
            }

            @Override
            public boolean matches(StoreInfo info) {
                return storePath.equals(storePath(info));
            }
        };
    }

    public static String storePath(StoreInfo info) {
        Class<?> clazz = info.getInterface();
        StoreRestResource annotation = AnnotationUtils.findAnnotation(clazz, StoreRestResource.class);
        String path = annotation == null ? null : annotation.path().trim();
        path = StringUtils.hasText(path) ? path
            : English.plural(StringUtils.uncapitalize(getSimpleName(info)));
        return path;
    }

    public static String getSimpleName(StoreInfo info) {
        Class<?> clazz = info.getDomainObjectClass();
        return clazz != null ? clazz.getSimpleName()
            : stripStoreName(info.getInterface());
    }

    public static String stripStoreName(Class<?> iface) {
        return iface.getSimpleName().replace("Store", "");
    }

    public static String storeLookupPath(String requestPath, URI baseUri) {
        Assert.notNull(requestPath, "requestPath must not be null");
        Assert.notNull(baseUri, "baseUri must not be null");

        requestPath = trimTrailingCharacter(requestPath, '/');

        if (baseUri.isAbsolute()) {
            throw new UnsupportedOperationException("Absolute BaseUri is not supported");
        }

        String uri = baseUri.toString();

        if (!StringUtils.hasText(uri)) {
            return requestPath;
        }

        uri = uri.startsWith("/") ? uri : "/".concat(uri);
        return requestPath.startsWith(uri) ? requestPath.substring(uri.length()) : null;
    }
}
