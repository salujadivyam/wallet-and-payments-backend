package com.payflow.auth;

import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {
    private final JwtDecoder decoder;

    public MeController(JwtDecoder decoder) {
        this.decoder = decoder;
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUser> me(
            @CookieValue(name = "payflow_access", defaultValue = "") String token) {
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            String subject = decoder.decode(token).getSubject();
            if (subject == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                    .body(new CurrentUser(UUID.fromString(subject)));
        } catch (BadJwtException | IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    public record CurrentUser(UUID id) {}
}
