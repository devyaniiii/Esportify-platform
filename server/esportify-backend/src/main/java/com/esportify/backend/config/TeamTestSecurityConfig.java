package com.esportify.backend.config;

import jakarta.servlet.DispatcherType;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@org.springframework.context.annotation.Profile("local-test")
public class TeamTestSecurityConfig {

    @Bean
    @Profile("local-test")
    @Order(2)
    public SecurityFilterChain teamTestFilterChain(
            HttpSecurity http,
            @Value("${TEAM_TEST_USER:user}") String user,
            @Value("${TEAM_TEST_PASSWORD:}") String password)
            throws Exception {

        http
        .securityMatcher(
        	    "/api/teams",
        	    "/api/teams/**",
        	    "/api/bookings",
        	    "/api/bookings/**",
        	    "/api/tournament-registrations",
        	    "/api/tournament-registrations/**"
        	)

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authenticationManager(auth -> {

                if (password.isBlank()
                        || !user.equals(auth.getName())
                        || auth.getCredentials() == null
                        || !MessageDigest.isEqual(
                            password.getBytes(
                                StandardCharsets.UTF_8
                            ),
                            auth.getCredentials()
                                .toString()
                                .getBytes(
                                    StandardCharsets.UTF_8
                                )
                        )) {

                    throw new BadCredentialsException(
                        "Invalid team credentials"
                    );
                }

                return new UsernamePasswordAuthenticationToken(
                    user,
                    null,
                    List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                    )
                );
            })

            .httpBasic(Customizer.withDefaults())

            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            );

        return http.build();
    }

    @Bean
    @Order(100)
    public SecurityFilterChain fallbackFilterChain(
            HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth
            .dispatcherTypeMatchers(
                DispatcherType.ERROR
            ).permitAll()
            .anyRequest().denyAll()
        );

        return http.build();
    }
}