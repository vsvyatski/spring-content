package internal.org.springframework.content.rest.controllers.resolvers;

import org.jspecify.annotations.Nullable;
import org.springframework.util.AntPathMatcher;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EntityResolvers extends ArrayList<EntityResolver> {

    @Serial
    private static final long serialVersionUID = -7652384665879868640L;

    public EntityResolution resolve(String path) {
        EntityResolver resolver = matchResolver(path);
        if (resolver == null) {
            throw new IllegalArgumentException(String.format("No entity resolver for path %s", path));
        }
        return resolver.resolve(path);
    }

    public boolean hasPropertyFor(String path) {
        EntityResolver resolver = matchResolver(path);
        return resolver != null && resolver.hasPropertyFor(path);
    }

    @Nullable
    private EntityResolver matchResolver(String path) {
        AntPathMatcher matcher = new AntPathMatcher();
        Comparator<String> patternComparator = matcher.getPatternComparator(path);

        List<String> entityUriTemplates = new ArrayList<>();
        for (EntityResolver resolver : this) {
            if (matcher.match(resolver.getMapping(), path)) {
                entityUriTemplates.add(resolver.getMapping());
            }
        }

        if (entityUriTemplates.isEmpty()) {
            return null;
        }

        if (entityUriTemplates.size() > 1) {
            entityUriTemplates.sort(patternComparator);
        }

        String bestMatch = entityUriTemplates.get(0);

        EntityResolver matchedEntityResolver = null;
        for (EntityResolver resolver : this) {
            if (bestMatch.equals(resolver.getMapping())) {
                matchedEntityResolver = resolver;
            }
        }

        return matchedEntityResolver;
    }
}