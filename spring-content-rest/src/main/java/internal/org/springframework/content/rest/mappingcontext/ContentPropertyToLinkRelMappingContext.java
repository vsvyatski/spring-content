package internal.org.springframework.content.rest.mappingcontext;

import org.springframework.content.commons.mappingcontext.ClassWalker;
import org.springframework.content.rest.RestResource;

import java.util.HashMap;
import java.util.Map;

public class ContentPropertyToLinkRelMappingContext {

    private final Map<Class<?>, Map<String, String>> mappings = new HashMap<>();

    public Map<String, String> getMappings(Class<?> domainClass) {
        Map<String, String> mappings = this.mappings.get(domainClass);
        if (mappings == null) {
            mappings = resolveMappings(domainClass);
        }
        return mappings;
    }

    private Map<String, String> resolveMappings(Class<?> domainClass) {
        RestResourceMappingBuilder visitor = new RestResourceMappingBuilder(RestResource::linkRel);
        ClassWalker walker = new ClassWalker(visitor);
        walker.accept(domainClass);
        Map<String, String> mappings = visitor.getMappings();
        this.mappings.put(domainClass, mappings);
        return mappings;
    }
}
