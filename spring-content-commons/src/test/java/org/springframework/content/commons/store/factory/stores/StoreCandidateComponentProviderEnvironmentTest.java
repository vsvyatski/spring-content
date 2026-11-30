package org.springframework.content.commons.store.factory.stores;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.test.support.factory.EnableTestStores;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles(StoreCandidateProfiles.CONTENT)
@ContextConfiguration(classes = StoreCandidateComponentProviderEnvironmentTest.StoreTestConfiguration.class)
@ExtendWith(SpringExtension.class)
public class StoreCandidateComponentProviderEnvironmentTest {

    @Autowired(required = false)
    private StoreTest.TestStore store;

    @Autowired(required = false)
    private ProfileScopedAssociativeUriStore associativeStore;

    @Autowired(required = false)
    private ProfileScopedContentUriStore contentStore;

    @Configuration
    @EnableTestStores
    public static class StoreTestConfiguration {
    }

    @Nested
    @DisplayName("Given two stores with profiles")
    class TwoStoresWithProfiles {
        @Test
        void shouldHaveStoreBean() {
            assertThat(store).isNotNull();
            assertThat(associativeStore).isNull();
            assertThat(contentStore).isNotNull();
        }
    }
}
