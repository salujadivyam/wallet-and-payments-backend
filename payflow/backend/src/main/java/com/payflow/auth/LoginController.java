package com.payflow.auth;

import jakarta.validation.Valid;
import java.time.Duration;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class LoginController {
    private final LoginService service;
    private final JwtService jwtService;

    public LoginController(LoginService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return service.authenticate(request)
                .map(this::signedIn)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    private ResponseEntity<LoginResponse> signedIn(UUID id) {
        ResponseCookie cookie = ResponseCookie.from("payflow_access", jwtService.issueAccessToken(id))
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMinutes(15))
                .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new LoginResponse(id));
    }

    public record LoginResponse(UUID id) {}
}
