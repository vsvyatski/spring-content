package internal.org.springframework.content.rest.it.boot;

import internal.org.springframework.content.rest.it.SecurityConfiguration;
import org.springframework.content.rest.config.RestConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.rest.webmvc.config.RepositoryRestMvcConfiguration;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

/**
 * REST MVC and permissive test security for integration Boot tests.
 *
 * @author Vladimir Svyatski
 */
@Configuration
@Import({
    RestConfiguration.class, SecurityConfiguration.class, DelegatingWebMvcConfiguration.class,
    RepositoryRestMvcConfiguration.class
})
public class RestBootWebConfig {
}