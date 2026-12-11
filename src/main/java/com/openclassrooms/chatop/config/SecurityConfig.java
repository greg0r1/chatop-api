package com.openclassrooms.chatop.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.openclassrooms.chatop.routes.ApiRoutes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Security configuration: JWT signing and validation, password hashing,
 * and the access rules of the HTTP routes.
 */
@Configuration
public class SecurityConfig {
    private final SecretKey secretKey;

    /**
     * Builds the HMAC key used to sign and verify the JWTs.
     *
     * @param secret the Base64-encoded secret, read from the "jwt.secret" property
     * @throws IllegalArgumentException if the decoded secret is shorter than 32 bytes
     */
    public SecurityConfig(@Value("${jwt.secret}") String secret) {
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("jwt.secret must be at least 32 bytes");
        }
        this.secretKey = new SecretKeySpec(keyBytes, 0, keyBytes.length, "HmacSHA256");
    }

    /**
     * Signs the JWTs issued by {@code JwtService} (HS256).
     */
    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
    }

    /**
     * Verifies the signature and the expiration of the JWT received in the Authorization header.
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(secretKey).build();
    }

    /**
     * Hashes the passwords with bcrypt (one-way, salted).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Defines the access rules: registration, login, Swagger, the uploaded pictures
     * and the "/error" page are public, every other route requires a valid JWT.
     * Sessions are stateless.
     *
     * @param http the Spring Security builder for the HTTP configuration
     * @return the configured filter chain
     * @throws Exception if the configuration cannot be built
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protection targets browser sessions based on cookies; the API is stateless
                // and authenticates with a Bearer token sent in a header, so it is not needed.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, ApiRoutes.Auth.REGISTER, ApiRoutes.Auth.LOGIN).permitAll()
                        .requestMatchers(ApiRoutes.Public.SWAGGER_UI_HTML, ApiRoutes.Public.SWAGGER_UI, ApiRoutes.Public.API_DOCS, ApiRoutes.Uploads.ROOT + "/**").permitAll()
                        // Errors are dispatched internally to "/error": without this rule,
                        // an error such as a 404 would itself be rejected with a 401.
                        .requestMatchers(ApiRoutes.Public.ERROR).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
