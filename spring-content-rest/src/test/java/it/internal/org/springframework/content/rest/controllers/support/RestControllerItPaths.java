package it.internal.org.springframework.content.rest.controllers.support;

/**
 * Standard controller IT URL layout: Spring Content store servlet under {@link #CONTENT_API}, Data REST under
 * {@link #DATA_REST} (see {@link internal.org.springframework.content.rest.support.StoreConfig} defaults).
 *
 * @author Vladimir Svyatski
 */
public final class RestControllerItPaths {

    public static final String CONTENT_BASE_URI_PROPERTY = "spring.content.rest.it.base-uri";

    public static final String DATA_REST_BASE_PATH_PROPERTY = "spring.data.rest.it.base-path";

    public static final String CONTENT_API = "/contentApi";

    public static final String DATA_REST = "/api";

    /**
     * {@link org.springframework.test.context.TestPropertySource#properties()} entry for {@link #CONTENT_BASE_URI_PROPERTY}.
     */
    public static final String CONTENT_BASE_URI = CONTENT_BASE_URI_PROPERTY + "=" + CONTENT_API;

    /**
     * {@link org.springframework.test.context.TestPropertySource#properties()} entry for {@link #DATA_REST_BASE_PATH_PROPERTY}.
     */
    public static final String DATA_REST_BASE_PATH = DATA_REST_BASE_PATH_PROPERTY + "=" + DATA_REST;

    private RestControllerItPaths() {
    }

    /**
     * Maps a Data REST {@code Location} header (under {@link #DATA_REST}) to a store URL under {@link #CONTENT_API}.
     */
    public static String storeFromDataRestLocation(String location, String contentSuffix) {
        String path = location;
        int schemeEnd = location.indexOf("://");
        if (schemeEnd >= 0) {
            int pathStart = location.indexOf('/', schemeEnd + 3);
            path = pathStart >= 0 ? location.substring(pathStart) : "/";
        }
        if (path.startsWith(DATA_REST)) {
            path = CONTENT_API + path.substring(DATA_REST.length());
        }
        if (!contentSuffix.isEmpty() && !contentSuffix.startsWith("/")) {
            contentSuffix = "/" + contentSuffix;
        }
        return path + contentSuffix;
    }
}
