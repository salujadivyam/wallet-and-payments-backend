package com.payflow.auth;

import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

@Configuration
public class JwtValidationConfig {
    @Bean
    JwtDecoder jwtDecoder(@Value("${PAYFLOW_JWT_SECRET}") String secret) {
        var key = new SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256");
        var decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        var audience = new JwtClaimValidator<List<String>>("aud",
                values -> values != null && values.contains("payflow-api"));
        var expiry = new JwtClaimValidator<Instant>("exp", Objects::nonNull);

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("payflow"), audience, expiry));
        return decoder;
    }
}
