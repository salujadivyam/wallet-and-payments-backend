package com.payflow.auth;

import java.util.Optional;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {
    private final RegistrationRepository repository;
    private final Argon2PasswordEncoder encoder =
            new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);

    public RegistrationService(RegistrationRepository repository) {
        this.repository = repository;
    }

    public Optional<RegisterResponse> register(RegisterRequest request) {
        String passwordHash = encoder.encode(request.password());
        return repository.createUser(request.email(), passwordHash);
    }
}
