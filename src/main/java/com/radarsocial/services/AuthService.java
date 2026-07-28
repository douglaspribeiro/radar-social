package com.radarsocial.services;

import com.radarsocial.models.AuthUser;
import com.radarsocial.repositories.AuthUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
public class AuthService {
    private static final int ITERATIONS = 210_000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final AuthUserRepository repository;

    public AuthService(AuthUserRepository repository) { this.repository = repository; }

    public AuthUser register(String email, String displayName, String password) {
        if (repository.findByEmail(email).isPresent()) throw new ResponseStatusException(CONFLICT, "E-mail ja cadastrado");
        if (password.length() < 12) throw new ResponseStatusException(UNAUTHORIZED, "A senha deve ter ao menos 12 caracteres");
        return repository.create(email, displayName, hash(password));
    }

    public AuthUser authenticate(String email, String password) {
        AuthUser user = repository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "E-mail ou senha invalidos"));
        if (!matches(password, user.passwordHash())) throw new ResponseStatusException(UNAUTHORIZED, "E-mail ou senha invalidos");
        return user;
    }

    public Optional<AuthUser> findById(long id) { return repository.findById(id); }

    private String hash(String password) {
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(derive(password, salt, ITERATIONS));
    }

    private boolean matches(String password, String encoded) {
        try {
            String[] parts = encoded.split(":");
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = derive(password, Base64.getDecoder().decode(parts[1]), Integer.parseInt(parts[0]));
            return java.security.MessageDigest.isEqual(expected, actual);
        } catch (Exception ignored) { return false; }
    }

    private byte[] derive(String password, byte[] salt, int iterations) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(password.toCharArray(), salt, iterations, 256)).getEncoded();
        } catch (Exception exception) { throw new IllegalStateException("Falha ao proteger senha", exception); }
    }
}
