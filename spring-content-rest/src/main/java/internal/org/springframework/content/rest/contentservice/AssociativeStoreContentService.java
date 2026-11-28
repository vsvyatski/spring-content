package internal.org.springframework.content.rest.contentservice;

import internal.org.springframework.content.rest.controllers.MethodNotAllowedException;
import internal.org.springframework.content.commons.store.service.StoreInfoOperations;
import internal.org.springframework.content.rest.io.AssociatedStoreResources;
import internal.org.springframework.content.rest.io.AssociatedStoreResource;
import internal.org.springframework.content.rest.io.RenderedResource;
import internal.org.springframework.content.rest.io.StoreResource;
import internal.org.springframework.content.rest.mappings.StoreByteRangeHttpRequestHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.content.commons.io.RangeableResource;
import org.springframework.content.commons.mappingcontext.ContentProperty;
import org.springframework.content.commons.property.PropertyPath;
import org.springframework.content.commons.store.AssociativeStore;
import org.springframework.content.rest.RestResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.WritableResource;
import org.springframework.data.repository.support.RepositoryInvoker;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;

import static java.lang.String.format;

public class AssociativeStoreContentService implements ContentService {

    private static final Logger logger = LoggerFactory.getLogger(AssociativeStoreContentService.class);

    private static final Map<Class<?>, StoreExportedMethodsMap> storeExportedMethods = new HashMap<>();

    private final RepositoryInvoker repoInvoker;
    private final StoreByteRangeHttpRequestHandler byteRangeRestRequestHandler;

    public AssociativeStoreContentService(RepositoryInvoker repoInvoker, StoreByteRangeHttpRequestHandler byteRangeRestRequestHandler) {
        this.repoInvoker = repoInvoker;
        this.byteRangeRestRequestHandler = byteRangeRestRequestHandler;
    }

    public static StoreExportedMethodsMap getExportedMethodsFor(Class<?> storeInterfaceClass) {
        StoreExportedMethodsMap exportMap = storeExportedMethods.get(storeInterfaceClass);
        if (exportMap == null) {
            storeExportedMethods.put(storeInterfaceClass, new StoreExportedMethodsMap(storeInterfaceClass));
            exportMap = storeExportedMethods.get(storeInterfaceClass);
        }

        return exportMap;
    }

    @Override
    public void getContent(HttpServletRequest request, HttpServletResponse response, HttpHeaders headers, Resource resource, MediaType resourceType)
        throws ResponseStatusException, MethodNotAllowedException {

        Method[] methodsToUse = getExportedMethodsFor(((StoreResource) resource).getStoreInfo().getInterface()).getResourceMethods();
        if (methodsToUse.length == 0) {
            throw new MethodNotAllowedException();
        }

        try {
            MediaType producedResourceType = null;
            List<MediaType> acceptedMimeTypes = headers.getAccept();
            if (!acceptedMimeTypes.isEmpty()) {
                MimeTypeUtils.sortBySpecificity(acceptedMimeTypes);
                for (MediaType acceptedMimeType : acceptedMimeTypes) {
                    if (acceptedMimeType.includes(resourceType) && matchParameters(acceptedMimeType, resourceType)) {
                        producedResourceType = resourceType;
                        break;

                    } else if (((StoreResource) resource).isRenderableAs(acceptedMimeType)) {
                        resource = new RenderedResource(((StoreResource) resource).renderAs(acceptedMimeType), resource);
                        producedResourceType = acceptedMimeType;
                        break;
                    }
                }

                if (producedResourceType == null) {
                    response.setStatus(HttpStatus.NOT_FOUND.value());
                    return;
                }
            }

            if (resource instanceof RangeableResource) {
                this.configureResourceForByteRangeRequest((RangeableResource) resource, headers);
            }

            request.setAttribute("SPRING_CONTENT_RESOURCE", resource);
            request.setAttribute("SPRING_CONTENT_CONTENTTYPE", producedResourceType);
        } catch (Exception e) {

            logger.error("Unable to retrieve content", e);

            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, format("Failed to handle request for %s", resource.getDescription()), e);
        }

        try {
            byteRangeRestRequestHandler.handleRequest(request, response);
        } catch (Exception e) {
            if (ContentStoreContentService.isClientAbortException(e)) {
                return;
            }
            logger.error("Unable to handle request", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, format("Failed to handle request for %s", resource.getDescription()), e);
        }
    }

    @Override
    public void setContent(HttpServletRequest request, HttpServletResponse response, HttpHeaders headers, Resource source, MediaType sourceMimeType, Resource target) throws IOException, MethodNotAllowedException {
        AssociatedStoreResource<?> storeResource = AssociatedStoreResources.requireAssociated(target);
        ContentProperty property = storeResource.getContentProperty();
        Object updateObject = storeResource.getAssociation();
        property.setMimeType(updateObject, sourceMimeType.toString());

        String originalFilename = source.getFilename();
        if (source.getFilename() != null && StringUtils.hasText(originalFilename)) {
            property.setOriginalFileName(updateObject, source.getFilename());
        }

        Method[] methodsToUse = getExportedMethodsFor(((StoreResource) target).getStoreInfo().getInterface()).getResourceMethods();

        if (methodsToUse.length == 0) {
            throw new MethodNotAllowedException();
        }

        long len = IOUtils.copyLarge(source.getInputStream(), ((WritableResource) target).getOutputStream());
        property.setContentLength(updateObject, len);

        repoInvoker.invokeSave(updateObject);
    }

    @Override
    public void unsetContent(Resource resource) throws MethodNotAllowedException {
        AssociatedStoreResource<?> storeResource = AssociatedStoreResources.requireAssociated(resource);
        ContentProperty property = storeResource.getContentProperty();
        Method[] methodsToUse = getExportedMethodsFor(((StoreResource) resource).getStoreInfo().getInterface()).getResourceMethods();

        if (methodsToUse.length == 0) {
            throw new MethodNotAllowedException();
        }

        Object updateObject = storeResource.getAssociation();

        try {
            storeResource.delete();
            StoreInfoOperations.unassociateEntity(storeResource.getStoreInfo(), updateObject, PropertyPath.from(property.getContentPropertyPath()));
            property.setContentLength(updateObject, 0);

            property.setMimeType(updateObject, null);

            property.setOriginalFileName(updateObject, null);

            repoInvoker.invokeSave(updateObject);
        } catch (IOException e) {
            logger.error("Unable to unset content for {}", resource.getDescription(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, format("Failed to unset content for %s", resource.getDescription()), e);
        }
    }

    private boolean matchParameters(MediaType acceptedMediaType, MediaType producableMediaType) {
        for (String name : producableMediaType.getParameters().keySet()) {
            String s1 = producableMediaType.getParameter(name);
            String s2 = acceptedMediaType.getParameter(name);
            if (StringUtils.hasText(s1) && StringUtils.hasText(s2) && !s1.equalsIgnoreCase(s2)) {
                return false;
            }
        }
        return true;
    }

    private void configureResourceForByteRangeRequest(RangeableResource resource, HttpHeaders headers) {
        if (headers.containsHeader(HttpHeaders.RANGE)) {
            resource.setRange(headers.getFirst(HttpHeaders.RANGE));
        }
    }

    public static class StoreExportedMethodsMap {

        private static final Method[] GET_RESOURCE_METHODS;

        static {
            GET_RESOURCE_METHODS = new Method[]{
                ReflectionUtils.findMethod(AssociativeStore.class, "getResource", Object.class, PropertyPath.class),
            };
        }

        private final Class<?> storeInterface;
        private final Method[] getResourceMethods;

        public StoreExportedMethodsMap(Class<?> storeInterface) {
            this.storeInterface = storeInterface;
            this.getResourceMethods = calculateExports();
        }

        public Method[] getResourceMethods() {
            return this.getResourceMethods;
        }

        private Method[] calculateExports() {
            List<Method> exportedMethods = new ArrayList<>(Arrays.asList(GET_RESOURCE_METHODS));
            List<Method> unexportedMethods = new ArrayList<>();

            for (Method m : exportedMethods) {
                for (Method dm : storeInterface.getDeclaredMethods()) {
                    if (!dm.isBridge()) {
                        if (dm.getName().equals(m.getName())) {
                            if (argsMatch(dm, m)) {

                                RestResource r = dm.getAnnotation(RestResource.class);
                                if (r != null && !r.exported()) {
                                    unexportedMethods.add(m);
                                }
                            }
                        }
                    }
                }
            }

            for (Method unexportedMethod : unexportedMethods) {
                exportedMethods.remove(unexportedMethod);
            }

            return exportedMethods.toArray(new Method[]{});
        }

        private boolean argsMatch(Method dm, Method m) {
            for (int i = 0; i < m.getParameterTypes().length; i++) {
                if (!m.getParameterTypes()[i].isAssignableFrom(dm.getParameterTypes()[i])) {

                    return false;
                }
            }

            return true;
        }
    }
}
