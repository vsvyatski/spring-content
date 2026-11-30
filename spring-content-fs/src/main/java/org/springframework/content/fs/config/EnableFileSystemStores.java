package org.springframework.content.fs.config;

import internal.org.springframework.content.fs.config.FileSystemStoreConfiguration;
import internal.org.springframework.content.fs.config.FileSystemStoreFactoryBean;
import internal.org.springframework.content.fs.config.FileSystemStoreRegistrar;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Import({FileSystemStoreRegistrar.class, FileSystemStoreConfiguration.class})
public @interface EnableFileSystemStores {

    /**
     * Alias for the {@link #basePackages()} attribute. Allows for more concise annotation
     * declarations e.g.: {@code @EnableJpaRepositories("org.my.pkg")} instead of
     * {@code @EnableJpaRepositories(basePackages="org.my.pkg")}.
     *
     * @return the base package names
     */
    @AliasFor("basePackages")
    String[] value() default {};

    /**
     * Base packages to scan for annotated components. {@link #value()} is an alias for
     * (and mutually exclusive with) this attribute. Use {@link #basePackageClasses()} for
     * a type-safe alternative to String-based package names.
     *
     * @return the base package names
     */
    @AliasFor("value")
    String[] basePackages() default {};

    /**
     * Type-safe alternative to {@link #basePackages()} for specifying the packages to
     * scan for annotated components. The package of each class specified will be scanned.
     * Consider creating a special no-op marker class or interface in each package that
     * serves no purpose other than being referenced by this attribute.
     *
     * @return the base package classes
     */
    Class<?>[] basePackageClasses() default {};

    /**
     * Returns the {@link FactoryBean} class to be used for each store instance.
     * Defaults to {@link FileSystemStoreFactoryBean}.
     *
     * @return content store factory bean class
     */
    Class<?> storeFactoryBeanClass() default FileSystemStoreFactoryBean.class;
}
