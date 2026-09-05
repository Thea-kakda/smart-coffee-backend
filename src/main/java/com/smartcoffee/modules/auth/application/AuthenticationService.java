package com.smartcoffee.modules.auth.application;

import com.smartcoffee.common.exception.*;
import com.smartcoffee.modules.auth.api.*;
import com.smartcoffee.modules.auth.domain.AuthSession;
import com.smartcoffee.modules.auth.persistence.AuthSessionRepository;
import com.smartcoffee.modules.auth.security.*;
import com.smartcoffee.modules.identity.domain.*;
import com.smartcoffee.modules.identity.persistence.*;
import java.time.Instant;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {
    public record Result(AuthResponse response, String refreshToken, Instant refreshExpiresAt) {
    }

    private final UserRepository users;
    private final UserCredentialRepository credentials;
    private final AuthSessionRepository sessions;
    private final PasswordEncoder passwords;
    private final JwtTokenService jwt;
    private final RefreshTokenService refresh;

    public AuthenticationService(UserRepository u, UserCredentialRepository c, AuthSessionRepository s,
            PasswordEncoder p, JwtTokenService j, RefreshTokenService r) {
        users = u;
        credentials = c;
        sessions = s;
        passwords = p;
        jwt = j;
        refresh = r;
    }

    @Transactional
    public Result register(RegisterRequest q) {
        String email = q.email().trim().toLowerCase();
        if (users.existsByNormalizedEmail(email))
            throw new ConflictException("DUPLICATE_RESOURCE", "Email already registered");
        User u = users.save(User.register(q.fullName(), q.email(), q.preferredLanguage()));
        credentials.save(new UserCredential(u.id(), passwords.encode(q.password())));
        return session(u);
    }

    @Transactional
    public Result login(LoginRequest q) {
        User u = users.findByNormalizedEmail(q.email().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        UserCredential c = credentials.findById(u.id())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (u.status() != UserStatus.ACTIVE || c.locked())
            throw new UnauthorizedException("Account unavailable");
        if (!passwords.matches(q.password(), c.passwordHash())) {
            c.failure();
            throw new UnauthorizedException("Invalid credentials");
        }
        c.success();
        return session(u);
    }

    @Transactional
    public Result refresh(String raw) {
        String hash = refresh.hash(raw);
        AuthSession old = sessions.findByRefreshTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh session"));
        if (!old.active())
            throw new UnauthorizedException("Refresh session expired");
        old.revoke();
        User u = users.findById(old.userId()).orElseThrow(() -> new UnauthorizedException("User unavailable"));
        return session(u, old.familyId());
    }

    @Transactional
    public void logout(String raw) {
        if (raw == null)
            return;
        sessions.findByRefreshTokenHash(refresh.hash(raw)).ifPresent(AuthSession::revoke);
    }

    @Transactional
    public void logoutAll(UUID userId) {
        sessions.revokeAll(userId);
    }

    private Result session(User u) {
        return session(u, UUID.randomUUID());
    }

    private Result session(User u, UUID family) {
        String raw = refresh.issue();
        Instant expiry = Instant.now().plus(jwt.refreshTtl());
        sessions.save(new AuthSession(u.id(), family, refresh.hash(raw), expiry));
        String access = jwt.access(u.id(), u.securityVersion(), Set.of());
        return new Result(new AuthResponse(u.id(), u.fullName(), u.email(), u.preferredLanguage(), access), raw,
                expiry);
    }
}
