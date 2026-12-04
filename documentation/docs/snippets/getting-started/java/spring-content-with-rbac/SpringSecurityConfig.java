package gettingstarted;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity
public class SpringSecurityConfig {

	@Autowired
	public void configureGlobalSecurity(AuthenticationManagerBuilder auth) throws Exception {
		auth.inMemoryAuthentication()
				.withUser(User.withUsername("paul").password("{noop}warren").roles("READER", "AUTHOR"))
				.withUser(User.withUsername("eric").password("{noop}wimp").roles("READER"));
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(c -> c
						.requestMatchers(HttpMethod.GET, "/files/**/content").hasRole("READER")
						.requestMatchers(HttpMethod.PUT, "/files/**/content").hasRole("AUTHOR")
						.requestMatchers(HttpMethod.DELETE, "/files/**/content").hasRole("AUTHOR")
						.anyRequest().permitAll())
				.httpBasic(Customizer.withDefaults())
				.sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		return http.build();
	}
}
