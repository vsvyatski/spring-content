package internal.org.springframework.content.rest.utils;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.rest.webmvc.PersistentEntityResourceAssembler;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.EmbeddedWrappers;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared helpers for Spring Data REST controller responses.
 *
 * @author Vladimir Svyatski
 */
@NullMarked
public final class ControllerUtils {

    private static final EmbeddedWrappers WRAPPERS = new EmbeddedWrappers(false);

    private ControllerUtils() {
    }

    public static <R extends RepresentationModel<?>> ResponseEntity<RepresentationModel<?>> toResponseEntity(
            HttpStatus status, @Nullable HttpHeaders headers, @Nullable R resource) {
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            httpHeaders.putAll(headers);
        }

        return new ResponseEntity<>(resource, httpHeaders, status);
    }

    private static CollectionModel<?> entitiesToResources(Page<?> page,
            PagedResourcesAssembler<Object> prAssembler,
            @Nullable PersistentEntityResourceAssembler assembler,
            Class<?> domainType) {

        if (page.getContent().isEmpty()) {
            return prAssembler.toEmptyModel(page, domainType);
        }

        Page<Object> objectPage = asObjectPage(page);
        if (assembler != null) {
            return prAssembler.toModel(objectPage, assembler);
        }
        return prAssembler.toModel(objectPage);
    }

    @SuppressWarnings("unchecked")
    private static Page<Object> asObjectPage(Page<?> page) {
        return (Page<Object>) page;
    }

    private static CollectionModel<?> entitiesToResources(Iterable<?> entities,
            @Nullable PersistentEntityResourceAssembler assembler, Class<?> domainType) {

        if (!entities.iterator().hasNext()) {
            List<Object> content = List.of(WRAPPERS.emptyCollectionOf(domainType));
            return CollectionModel.of(content, getDefaultSelfLink());
        }

        if (assembler != null) {
            @SuppressWarnings("unchecked")
            Iterable<Object> objects = (Iterable<Object>) entities;
            return assembler.toCollectionModel(objects).add(getDefaultSelfLink());
        }

        List<EntityModel<?>> resources = new ArrayList<>();
        for (Object obj : entities) {
            if (obj == null) {
                continue;
            }
            resources.add(EntityModel.of(obj));
        }

        return CollectionModel.of(resources, getDefaultSelfLink());
    }

    private static Link getDefaultSelfLink() {
        return Link.of(ServletUriComponentsBuilder.fromCurrentRequest().build().toUriString());
    }

    public static CollectionModel<?> toCollectionModel(@Nullable Iterable<?> source,
            PagedResourcesAssembler<Object> prAssembler,
            @Nullable PersistentEntityResourceAssembler assembler,
            Class<?> domainType) {

        if (source instanceof Page<?> page) {
            return entitiesToResources(page, prAssembler, assembler, domainType);
        }
        if (source != null) {
            return entitiesToResources(source, assembler, domainType);
        }
        return CollectionModel.empty();
    }
}
