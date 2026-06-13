package com.ogidazepam.api_gateway.config;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.SecretKey;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private final String secret;

    public SecurityConfig(@Value("${jwt.secret}") String secret){
        this.secret = secret;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http){
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/api/auth/**").permitAll()
                        .pathMatchers("/api/products/**").permitAll()
                        .pathMatchers("/api/carts/**").permitAll()
                        .pathMatchers("/api/orders/**").permitAll()
                        .pathMatchers("/api/payments/**").permitAll()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth ->
                    oauth.jwt(Customizer.withDefaults())
                )
                .build();
    }

    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder(){
        return NimbusReactiveJwtDecoder
                .withSecretKey(generateKey())
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
    }

    private SecretKey generateKey(){
        byte[] k = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(k);
    }
}
