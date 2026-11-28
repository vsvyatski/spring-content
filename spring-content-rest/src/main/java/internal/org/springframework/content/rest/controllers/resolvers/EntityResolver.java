package internal.org.springframework.content.rest.controllers.resolvers;

public interface EntityResolver {
    String getMapping();

    EntityResolution resolve(String path);

    boolean hasPropertyFor(String path);
}
