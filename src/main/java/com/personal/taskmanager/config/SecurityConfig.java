package com.personal.taskmanager.config;

import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.personal.taskmanager.security.CustomAccessDeniedHandler;
import com.personal.taskmanager.security.CustomAuthenticationEntryPoint;

import jakarta.servlet.DispatcherType;

@Configuration // Declares a Spring configuration class
@EnableMethodSecurity
public class SecurityConfig {

    @Bean // Registers the returned object with Spring's IoC container
    public SecurityFilterChain securityFilterChain(
            // Builder used to configure HTTP security
            HttpSecurity http,
            CustomAuthenticationEntryPoint entryPoint,
            CustomAccessDeniedHandler deniedHandler
        ) throws Exception {

        // Defines authorization rules
        http.authorizeHttpRequests(auth -> auth
                // Allows internal error distatches to proceed while ordinary requests remain
                // protected
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.GET, "/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/users").permitAll()
                .anyRequest() // Matches every incoming request
                .authenticated()) // Requires authentication
                .exceptionHandling(exception -> exception
                    .authenticationEntryPoint(entryPoint)
                    .accessDeniedHandler(deniedHandler)
                )
                .httpBasic(baskc -> baskc
                    .authenticationEntryPoint(entryPoint)
                ); // Emables HTTP Basic authentication

        return http.build(); // Constructs the configured security filter chain
    }

    // Make spring manage a signle password encoder instance by default
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
}