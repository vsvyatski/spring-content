package org.springframework.data.rest.versioning;

import internal.org.springframework.content.rest.utils.ControllerUtils;
import internal.org.springframework.content.rest.utils.RepositoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.support.Repositories;
import org.springframework.data.repository.support.RepositoryInvoker;
import org.springframework.data.rest.core.mapping.ResourceMetadata;
import org.springframework.data.rest.webmvc.PersistentEntityResourceAssembler;
import org.springframework.data.rest.webmvc.RepositoryRestController;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.data.rest.webmvc.RootResourceInformation;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ReflectionUtils;
import org.springframework.versions.LockingAndVersioningRepository;
import org.springframework.versions.VersionInfo;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;

@RepositoryRestController
public class LockingAndVersioningRestController {

    private static final String ENTITY_LOCK_MAPPING = "/{repository}/{id}/lock";
    private static final String ENTITY_VERSION_MAPPING = "/{repository}/{id}/version";
    private static final String ENTITY_FIND_ALL_LATEST_VERSION_MAPPING = "/{repository}/findAllVersionsLatest";
    private static final String FIND_ALL_VERSIONS_METHOD_MAPPING = "/{repository}/{id}/findAllVersions";

    private static final Method LOCK_METHOD = requireRepositoryMethod("lock", Object.class);
    private static final Method UNLOCK_METHOD = requireRepositoryMethod("unlock", Object.class);
    private static final Method VERSION_METHOD = requireRepositoryMethod("version", Object.class, VersionInfo.class);
    private static final Method FIND_ALL_LATEST_VERSION_METHOD = requireRepositoryMethod("findAllVersionsLatest", Class.class);
    private static final Method FIND_ALL_VERSIONS_METHOD = requireRepositoryMethod("findAllVersions", Object.class, Sort.class);

    private final Repositories repositories;
    private final PagedResourcesAssembler<Object> pagedResourcesAssembler;

    @Autowired
    public LockingAndVersioningRestController(Repositories repositories, PagedResourcesAssembler<Object> assembler) {
        this.repositories = repositories;
        this.pagedResourcesAssembler = assembler;
    }

    @ResponseBody
    @RequestMapping(value = ENTITY_LOCK_MAPPING, method = RequestMethod.PUT)
    public ResponseEntity<Void> lock(RootResourceInformation repoInfo, @PathVariable("id") String id)
        throws ResourceNotFoundException {

        Object domainObj = loadEntity(repoInfo, id);
        domainObj = invokeRepositoryMethod(LOCK_METHOD, versioningRepository(domainObj), domainObj);

        if (domainObj != null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @ResponseBody
    @RequestMapping(value = ENTITY_LOCK_MAPPING, method = RequestMethod.DELETE)
    public ResponseEntity<Void> unlock(RootResourceInformation repoInfo, @PathVariable("id") String id)
        throws ResourceNotFoundException {

        Object domainObj = loadEntity(repoInfo, id);
        domainObj = invokeRepositoryMethod(UNLOCK_METHOD, versioningRepository(domainObj), domainObj);

        if (domainObj != null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @ResponseBody
    @RequestMapping(value = ENTITY_VERSION_MAPPING, method = RequestMethod.PUT)
    public ResponseEntity<EntityModel<?>> version(
        RootResourceInformation repoInfo,
        @PathVariable("id") String id,
        @RequestBody VersionInfo info,
        PersistentEntityResourceAssembler assembler) throws ResourceNotFoundException {

        Object domainObj = loadEntity(repoInfo, id);
        domainObj = invokeRepositoryMethod(VERSION_METHOD, versioningRepository(domainObj), domainObj, info);

        if (domainObj != null) {
            return new ResponseEntity<>(assembler.toFullResource(domainObj), HttpStatus.OK);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @ResponseBody
    @RequestMapping(value = ENTITY_FIND_ALL_LATEST_VERSION_MAPPING, method = RequestMethod.GET)
    public CollectionModel<?> findAllLatestVersion(
        RootResourceInformation repoInfo,
        PersistentEntityResourceAssembler assembler,
        @PathVariable("repository") String repository) throws ResourceNotFoundException {

        RepositoryInformation repositoryInfo = RepositoryUtils.findRepositoryInformation(repositories, repository);
        if (repositoryInfo == null) {
            throw new ResourceNotFoundException();
        }
        Class<?> domainType = repositoryInfo.getDomainType();

        Object repo = repositories.getRepositoryFor(domainType).orElseThrow(ResourceNotFoundException::new);
        List<?> results = invokeRepositoryList(FIND_ALL_LATEST_VERSION_METHOD, repo, domainType);

        ResourceMetadata metadata = repoInfo.getResourceMetadata();
        return ControllerUtils.toCollectionModel(results, pagedResourcesAssembler, assembler, metadata.getDomainType());
    }

    @ResponseBody
    @RequestMapping(value = FIND_ALL_VERSIONS_METHOD_MAPPING, method = RequestMethod.GET)
    public CollectionModel<?> findAllVersions(
        RootResourceInformation repoInfo,
        PersistentEntityResourceAssembler assembler,
        @PathVariable("id") String id,
        Sort sort) throws ResourceNotFoundException {

        Object domainObj = loadEntity(repoInfo, id);

        List<?> results = invokeRepositoryList(
            FIND_ALL_VERSIONS_METHOD, versioningRepository(domainObj), domainObj, sort);

        ResourceMetadata metadata = repoInfo.getResourceMetadata();
        return ControllerUtils.toCollectionModel(results, pagedResourcesAssembler, assembler, metadata.getDomainType());
    }

    private Object loadEntity(RootResourceInformation repoInfo, String id) {
        RepositoryInvoker invoker = repoInfo.getInvoker();
        if (invoker == null) {
            throw new ResourceNotFoundException();
        }
        return invoker.invokeFindById(id).orElseThrow(ResourceNotFoundException::new);
    }

    private Object versioningRepository(Object domainObj) {
        return repositories.getRepositoryFor(domainObj.getClass()).orElseThrow(ResourceNotFoundException::new);
    }

    private static Method requireRepositoryMethod(String name, Class<?>... parameterTypes) {
        Method method = ReflectionUtils.findMethod(LockingAndVersioningRepository.class, name, parameterTypes);
        return Objects.requireNonNull(method, "LockingAndVersioningRepository." + name);
    }

    private static Object invokeRepositoryMethod(Method method, Object target, Object... arguments) {
        return ReflectionUtils.invokeMethod(Objects.requireNonNull(method), target, arguments);
    }

    private static List<?> invokeRepositoryList(Method method, Object target, Object... arguments) {
        return (List<?>) invokeRepositoryMethod(method, target, arguments);
    }
}
