package com.payflow.auth;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RegistrationRepository {
    private final JdbcClient jdbc;

    public RegistrationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }
    public Optional<RegisterResponse> createUser(String email, String passwordHash) {
        return jdbc.sql("""
                INSERT INTO payflow.app_user (email, password_hash)
                VALUES (:email, :passwordHash)
                ON CONFLICT (lower(email)) DO NOTHING
                RETURNING id, email
                """)
                .param("email", email)
                .param("passwordHash", passwordHash)
                .query((row, index) -> new RegisterResponse(
                        row.getObject("id", UUID.class), row.getString("email")))
                .optional();
    }
}