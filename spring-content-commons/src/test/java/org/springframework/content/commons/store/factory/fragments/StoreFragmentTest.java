package org.springframework.content.commons.store.factory.fragments;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.fragments.ContentStoreAware;
import org.springframework.content.commons.fragments.ParameterTypeAware;
import org.springframework.content.commons.store.ContentStore;
import org.springframework.content.test.support.factory.EnableTestStores;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.Serializable;

import static org.assertj.core.api.Assertions.assertThat;

@ContextConfiguration(classes = StoreFragmentTest.StoreTestConfiguration.class)
@ExtendWith(SpringExtension.class)
public class StoreFragmentTest {

    @Autowired
    private ApplicationContext context;

    public interface TestContentStore extends ContentStore<Object, Serializable>, Customization {
    }

    public interface Customization {
        String greet(String name);
    }

    @Configuration
    @EnableTestStores
    public static class StoreTestConfiguration {

        static final String GREETING_DEPENDENCY = "Spring Content";

        @SuppressWarnings("SameReturnValue")
        @Bean
        String greetingDependency() {
            return GREETING_DEPENDENCY;
        }
    }

    public static class CustomizationImpl implements Customization, ContentStoreAware {

        @Autowired
        private String bean;

        private Class<?> domainClass;
        private Class<?> idClass;

        @Override
        public String greet(String name) {
            return "Hello " + bean + " " + name;
        }

        public String getBean() {
            return bean;
        }

        public void setBean(String bean) {
            this.bean = bean;
        }

        public Class<?> getDomainClass() {
            return domainClass;
        }

        @Override
        public void setDomainClass(Class<?> domainClass) {
            this.domainClass = domainClass;
        }

        public Class<?> getIdClass() {
            return idClass;
        }

        @Override
        public void setIdClass(Class<?> idClass) {
            this.idClass = idClass;
        }

        @Override
        public void setContentStore(ContentStore<Object, Serializable> store) {
        }
    }

    @Test
    void shouldWireThroughParameterTypeAwareContract() {
        Class<?>[] arguments = {Object.class, Serializable.class};
        ParameterTypeAware aware = types -> assertThat(types).containsExactly(arguments);
        aware.setGenericArguments(arguments);
    }

    @Test
    void shouldWireThroughContentStoreAwareContract() {
        CustomizationImpl impl = new CustomizationImpl();
        impl.setDomainClass(Object.class);
        impl.setIdClass(Serializable.class);
        impl.setContentStore(null);

        assertThat(impl.getDomainClass()).isEqualTo(Object.class);
        assertThat(impl.getIdClass()).isEqualTo(Serializable.class);
    }

    @Nested
    @DisplayName("Given a store definition")
    class StoreDefinitionCases {
        @Nested
        @DisplayName("Given the application context")
        class ApplicationContext {
            @Test
            void shouldSupportExtension() {
                assertThat(context.getBean(TestContentStore.class)).isNotNull();
                String greetingDependency = StoreTestConfiguration.GREETING_DEPENDENCY;
                assertThat(context.getBean(CustomizationImpl.class).getBean()).isEqualTo(greetingDependency);
                assertThat(context.getBean(CustomizationImpl.class).getDomainClass()).isEqualTo(Object.class);
                assertThat(context.getBean(CustomizationImpl.class).getIdClass()).isEqualTo(Serializable.class);
                assertThat(context.getBean(TestContentStore.class).greet("World"))
                    .isEqualTo("Hello " + greetingDependency + " World");
            }
        }
    }
}
