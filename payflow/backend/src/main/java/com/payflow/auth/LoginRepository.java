package com.payflow.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class LoginRepository {
    private final JdbcClient jdbc;

    public LoginRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<Credentials> findByEmail(String email) {
        return jdbc.sql("""
                SELECT id, password_hash
                FROM payflow.app_user
                WHERE lower(email) = lower(:email)
                """)
                .param("email", email)
                .query((row, index) -> new Credentials(
                        row.getObject("id", UUID.class),
                        row.getString("password_hash")))
                .optional();
    }

    record Credentials(UUID id, String passwordHash) {
        @Override
        public String toString() {
            return "Credentials[redacted]";
        }
    }
}
