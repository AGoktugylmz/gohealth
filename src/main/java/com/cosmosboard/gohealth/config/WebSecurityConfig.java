package com.cosmosboard.gohealth.config;

import com.cosmosboard.gohealth.security.JwtAuthenticationEntryPoint;
import com.cosmosboard.gohealth.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.cors()
                .and()
                .csrf()
                .disable()
                .exceptionHandling()
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
            .and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
                .authorizeRequests()
                .antMatchers(
                    "/",
                    "/v1/auth/**",
                    "/v1/media/**",
                    "/v1/shared/**",
                    "/assets/**",
                    "/api-docs/**",
                    "/swagger-ui/**",
                    "/ws/**",
                    "/actuator**/**"
                )
                .permitAll()
                .antMatchers(HttpMethod.GET, "/v1/demands").permitAll()
                .antMatchers("/v1/admin/**").hasAuthority("ADMIN")
                .anyRequest().authenticated()
            .and()
                .headers().frameOptions().disable()
            .and()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}