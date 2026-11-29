package it.internal.org.springframework.content.rest.controllers;

import internal.org.springframework.content.rest.support.EntityConfig;
import internal.org.springframework.content.rest.support.JsonMappedContentEntity;
import internal.org.springframework.content.rest.support.JsonMappedContentEntityRepository;
import internal.org.springframework.content.rest.support.JsonMappedContentEntityStore;
import internal.org.springframework.content.rest.support.StoreConfig;
import internal.org.springframework.content.rest.support.TestStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.WritableResource;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPaths;
import it.internal.org.springframework.content.rest.controllers.support.RestControllerItPropertySource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebAppConfiguration
@ContextConfiguration(classes = {
    StoreConfig.class, EntityConfig.class, DelegatingWebMvcConfiguration.class, RepositoryRestMvcConfiguration.class,
    RestConfiguration.class
})
@ActiveProfiles("store")
@RestControllerItPropertySource
@Transactional
@ExtendWith(SpringExtension.class)
class ContentHandlerMappingPatternsTest {

    @Autowired
    private RestConfiguration restConfiguration;

    @Autowired
    @Qualifier("contentHandlerMapping")
    private RequestMappingHandlerMapping contentHandlerMapping;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private TestStore testStore;

    @Autowired
    private JsonMappedContentEntityRepository jsonMappedContentEntityRepository;

    @Autowired
    private JsonMappedContentEntityStore jsonMappedContentEntityStore;

    @Test
    void contentBaseUriAndTestStoreMapping() throws Exception {
        assertThat(restConfiguration.getBaseUri().toString()).isEqualTo(RestControllerItPaths.CONTENT_API);

        String patterns = contentHandlerMapping.getHandlerMethods().keySet().stream()
            .map(RequestMappingInfo::getPathPatternsCondition)
            .filter(Objects::nonNull)
            .flatMap(condition -> condition.getPatternValues().stream())
            .collect(Collectors.joining(";"));

        assertThat(patterns).contains(RestControllerItPaths.CONTENT_API + "/{store}");

        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        String path = "/patterns-smoke.txt";
        Resource loaded = Objects.requireNonNull(testStore.getResource(path));
        assertThat(loaded).isInstanceOf(WritableResource.class);
        WritableResource resource = (WritableResource) loaded;
        try (var out = Objects.requireNonNull(resource.getOutputStream())) {
            out.write("ok".getBytes());
        }
        mockMvc.perform(get(RestControllerItPaths.CONTENT_API + "/testStore" + path).accept(MediaType.TEXT_PLAIN)).andExpect(status().isOk());
    }

    @Test
    void contentBaseUriAndEntityContentGet() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        JsonMappedContentEntity entity = jsonMappedContentEntityRepository.save(new JsonMappedContentEntity());
        entity = jsonMappedContentEntityStore.setContent(entity,
            new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));
        entity.setMimeType(MediaType.TEXT_PLAIN_VALUE);
        entity = jsonMappedContentEntityRepository.save(entity);
        assertThat(entity.getContentId()).isNotNull();

        String shortcut = RestControllerItPaths.CONTENT_API + "/jsonMappedContentEntities/" + entity.getId();
        String qualified = shortcut + "/content";
        mockMvc.perform(get(shortcut).accept(MediaType.TEXT_PLAIN)).andExpect(status().isOk());
        mockMvc.perform(get(qualified).accept(MediaType.TEXT_PLAIN)).andExpect(status().isOk());
    }
}
