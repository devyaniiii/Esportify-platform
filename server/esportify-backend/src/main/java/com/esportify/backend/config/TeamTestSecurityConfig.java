package com.esportify.backend.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@Profile("local-test")
public class TeamTestSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain teamTestFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.ignoringRequestMatchers(
                    "/api/teams",
                    "/api/teams/**"
            ))

            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                .requestMatchers(
                    "/api/teams",
                    "/api/teams/**"
                ).authenticated()

                .anyRequest().denyAll()
            )

            .httpBasic(withDefaults());

        return http.build();
    }
}