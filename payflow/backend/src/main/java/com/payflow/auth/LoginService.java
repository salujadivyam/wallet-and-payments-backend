package com.payflow.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    private final LoginRepository repository;
    private final Argon2PasswordEncoder encoder =
            new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
    private final String dummyHash = encoder.encode("unused-login-placeholder");

    public LoginService(LoginRepository repository) {
        this.repository = repository;
    }

    public Optional<UUID> authenticate(LoginRequest request) {
        var account = repository.findByEmail(request.email());
        String hash = account.map(LoginRepository.Credentials::passwordHash)
                .orElse(dummyHash);

        if (!encoder.matches(request.password(), hash)) {
            return Optional.empty();
        }

        return account.map(LoginRepository.Credentials::id);
    }
}
