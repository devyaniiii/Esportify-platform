package com.esportify.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Configuration
@org.springframework.context.annotation.Profile("local-test")
public class EventsSecurityConfig {
    @Bean @Order(1)
    SecurityFilterChain eventsSecurityFilterChain(HttpSecurity http,
        @Value("${app.cors.allowed-origins:http://localhost:5173}") List<String> origins,
        @Value("${app.events.admin-user:events-admin}") String user,
        @Value("${app.events.admin-password:}") String password) throws Exception {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        http.securityMatcher(
        	    "/api/scrims",
        	    "/api/scrims/**",
        	    "/api/tournaments",
        	    "/api/tournaments/**",
        	    "/api/results",
        	    "/api/results/**"
        	)
            .cors(c -> c.configurationSource(source)).csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationManager(auth -> {
                if (password.isBlank() || !user.equals(auth.getName()) || auth.getCredentials() == null ||
                    !MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8), auth.getCredentials().toString().getBytes(StandardCharsets.UTF_8)))
                    throw new BadCredentialsException("Invalid events credentials");
                return new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
            })
            .httpBasic(Customizer.withDefaults())
            .authorizeHttpRequests(a -> a.requestMatchers(HttpMethod.GET, "/**").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll().anyRequest().hasRole("ADMIN"));
        return http.build();
    }
}
