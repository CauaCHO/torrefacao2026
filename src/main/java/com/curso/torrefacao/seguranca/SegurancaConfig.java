package com.curso.torrefacao.seguranca;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SegurancaConfig {
    @Bean
    BCryptPasswordEncoder senhas() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKeySpec chaveJwt(@Value("${JWT_SECRET:}") String segredo, Environment ambiente) {
        if (segredo.isBlank() && ambiente.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalArgumentException("Configure JWT_SECRET para produção");
        }
        var bytes = segredo.isBlank() ? new byte[32] : Base64.getDecoder().decode(segredo);
        if (segredo.isBlank()) {
            new java.security.SecureRandom().nextBytes(bytes);
        }
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET deve conter pelo menos 32 bytes em Base64");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder emissor(SecretKeySpec chave) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chave));
    }

    @Bean
    JwtDecoder verificador(SecretKeySpec chave, JdbcClient banco) {
        var decoder = NimbusJwtDecoder.withSecretKey(chave).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("torrefacao2026"), token -> {
                    java.util.UUID familia;
                    try {
                        familia = java.util.UUID.fromString(token.getClaimAsString("sid"));
                    } catch (IllegalArgumentException | NullPointerException e) {
                        return sessaoInvalida();
                    }
                    boolean ativa = banco.sql("""
                            select exists (select 1 from sessao_refresh where familia = :familia
                            and not revogada and not consumida and expira_em > current_timestamp)
                            """).param("familia", familia).query(Boolean.class).single();
                    return ativa ? OAuth2TokenValidatorResult.success() : sessaoInvalida();
                }));
        return decoder;
    }

    private OAuth2TokenValidatorResult sessaoInvalida() {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Sessão inativa", null));
    }

    @Bean
    SecurityFilterChain regras(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh",
                                "/api/auth/logout").permitAll()
                        .requestMatchers("/api/admin/**").hasAuthority("SCOPE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/colaboradores").hasAuthority("SCOPE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/**").hasAuthority("SCOPE_ADMIN")
                        .requestMatchers("/api/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/**").hasAnyAuthority("SCOPE_ADMIN", "SCOPE_OPERADOR")
                        .anyRequest().permitAll())
                .oauth2ResourceServer(o -> o.jwt(jwt -> {}))
                .build();
    }
}
