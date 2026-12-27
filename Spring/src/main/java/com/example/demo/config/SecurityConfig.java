package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Tells Spring this class contains setup (configuration) code, read once at startup
@Configuration
public class SecurityConfig {

    /**
     * Builds the security rules: the checkpoints every request passes through.
     * - CORS: let the browser talk to this API from websites the project is set to trust
     * - CSRF: turned off, because we use tokens (JWT) instead of login cookies
     * - Request rules: which endpoints are open and which need a token
     * - Token check: verify the Keycloak token sent with each request
     */
    // @Bean = a recipe Spring runs once at startup; it keeps the result and uses it as the security rules
    @Bean
    // HttpSecurity is a blank rule-builder that Spring hands to us; "throws Exception" is needed by build()
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
                // Turn on the CORS checkpoint; it reads the rules from corsConfigurationSource() below
                .cors(Customizer.withDefaults())
                // Turn off CSRF protection; it only matters for cookie-based logins, and blocks POSTs otherwise
                .csrf(csrf -> csrf.disable())
                // Start the list of request rules; the first matching rule wins, so order matters
                .authorizeHttpRequests(auth -> auth
                        // Rule 1: HTTP requests to endpoints that are allowed without a token
                        .requestMatchers(HttpMethod.GET, "/status", "/app-users").permitAll()
                        .requestMatchers(HttpMethod.POST, "/app-users", "/app-users/{id}").permitAll()
                        // Rule 2 catch-all - everything else needs a valid token
                        .anyRequest().authenticated())
                // Check tokens on incoming requests: this app only verifies tokens, Keycloak issues them
                // jwt(...) = tokens are JWTs; defaults read the issuer-uri from application.properties
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        // Finish building the rules and hand them to Spring
        return http.build();
    }

    /**
     * This method builds the CORS rules: which websites (origins) may talk to this API,
     * with which HTTP methods and headers. It applies to every path ("/**").
     */
    // @Bean = Spring runs this once and keeps the result; the .cors(...) line above finds it
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration corsConfiguration = new CorsConfiguration();
        // Only pages from this address (our React app) may call the API
        corsConfiguration.setAllowedOrigins(List.of("http://localhost:5173"));
        // HTTP methods the browser may use (OPTIONS is the browser's automatic permission check)
        corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Headers the browser may send: the token (Authorization) and the body type (Content-Type)
        corsConfiguration.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        // A lookup table that connects URL patterns to CORS rules
        UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource = new UrlBasedCorsConfigurationSource();
        // Apply the rules above to every path in the app ("/**" means all)
        urlBasedCorsConfigurationSource.registerCorsConfiguration("/**", corsConfiguration);

        // Hand the lookup table to Spring
        return urlBasedCorsConfigurationSource;
    }

}