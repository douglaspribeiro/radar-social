package com.radarsocial.repositories;

import com.radarsocial.models.AuthUser;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AuthUserRepository {
    private final JdbcClient jdbc;

    public AuthUserRepository(JdbcClient jdbc) { this.jdbc = jdbc; }

    public Optional<AuthUser> findByEmail(String email) {
        return jdbc.sql("select id, email, display_name, password_hash from auth_users where email = :email")
                .param("email", email.trim().toLowerCase())
                .query((rs, row) -> new AuthUser(rs.getLong("id"), rs.getString("email"),
                        rs.getString("display_name"), rs.getString("password_hash"))).optional();
    }

    public Optional<AuthUser> findById(long id) {
        return jdbc.sql("select id, email, display_name, password_hash from auth_users where id = :id")
                .param("id", id).query((rs, row) -> new AuthUser(rs.getLong("id"), rs.getString("email"),
                        rs.getString("display_name"), rs.getString("password_hash"))).optional();
    }

    public AuthUser create(String email, String displayName, String passwordHash) {
        jdbc.sql("insert into auth_users (email, display_name, password_hash) values (:email, :name, :hash)")
                .param("email", email.trim().toLowerCase()).param("name", displayName.trim())
                .param("hash", passwordHash).update();
        return findByEmail(email).orElseThrow();
    }
}
