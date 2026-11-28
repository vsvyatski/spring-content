package internal.org.springframework.content.rest.mappingcontext;

import org.springframework.content.commons.annotations.ContentId;
import org.springframework.content.commons.mappingcontext.ClassVisitor;
import org.springframework.content.commons.mappingcontext.ClassWalker;
import org.springframework.content.commons.utils.ContentPropertyUtils;
import org.springframework.content.rest.RestResource;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class RestResourceMappingBuilder implements ClassVisitor {

    private final Function<RestResource, String> segmentProvider;
    private final Stack<String> segments = new Stack<>();
    private final Stack<String> uriSegments = new Stack<>();
    private final Map<String, String> mappings = new HashMap<>();

    private final Map<String, Boolean> visited = new HashMap<>();
    private final Map<String, Boolean> looseModes = new HashMap<>();

    public RestResourceMappingBuilder(Function<RestResource, String> segmentProvider) {
        this.segmentProvider = segmentProvider;
    }

    @Override
    public boolean visitClass(String path, Class<?> clazz) {
        visited.put(clazz + ":" + String.join("/", segments), false);
        looseModes.put(clazz + ":" + String.join("/", segments), ContentPropertyUtils.contentIdFieldCount(clazz) == 1);
        return true;
    }

    @Override
    public boolean visitFieldBefore(String path, Class<?> clazz, Field f) {
        if (isObject(f) ||
            (f.isAnnotationPresent(ContentId.class) && looseModes.get(clazz + ":" + String.join("/", segments)) == Boolean.FALSE ||
                f.isAnnotationPresent(ContentId.class) && looseModes.get(clazz + ":" + String.join("/", segments)) == Boolean.TRUE && segments.isEmpty())) {
            RestResource restResource = f.getAnnotation(RestResource.class);
            if (restResource != null) {
                String segment = segmentProvider.apply(restResource);
                if (StringUtils.hasLength(segment)) {
                    segments.push(segment);
                } else {
                    if (f.isAnnotationPresent(ContentId.class)) {
                        segments.push(ClassWalker.propertyName(f.getName()));
                    } else {
                        segments.push(f.getName());
                    }
                }
            } else {
                if (f.isAnnotationPresent(ContentId.class)) {
                    segments.push(ClassWalker.propertyName(f.getName()));
                } else {
                    segments.push(f.getName());
                }
            }
            if (f.isAnnotationPresent(ContentId.class)) {
                uriSegments.push(ClassWalker.propertyName(f.getName()));
            } else {
                uriSegments.push(f.getName());
            }
            visited.put(clazz + ":" + String.join("/", segments), true);
        }
        return true;
    }

    @Override
    public boolean visitField(String path, Class<?> clazz, Field f) {
        if (f.isAnnotationPresent(ContentId.class)) {
            mappings.put(String.join("/", uriSegments), String.join("/", segments));
        }

        return true;
    }

    @Override
    public boolean visitFieldAfter(String path, Class<?> clazz, Field f) {
        if (visited.get(clazz + ":" + String.join("/", segments)) == true) {
            segments.pop();
            uriSegments.pop();
        }
        return true;
    }

    @Override
    public void visitClassEnd(String path, Class<?> clazz) {
    }

    public Map<String, String> getMappings() {
        return mappings;
    }

    public Map<String, String> getInverseMappings() {
        return mappings.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
    }

    private boolean isObject(Field field) {
        return !field.getType().isPrimitive() &&
            !field.getType().equals(String.class) &&
            !field.getType().equals(UUID.class) &&
            !field.getType().isEnum() &&
            !ContentPropertyUtils.isWrapperType(field.getType()) &&
            !ContentPropertyUtils.isRelationshipField(field);
    }
}
