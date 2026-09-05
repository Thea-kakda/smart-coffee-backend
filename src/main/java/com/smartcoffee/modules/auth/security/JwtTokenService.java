package com.smartcoffee.modules.auth.security;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm; 
import org.springframework.security.oauth2.jwt.*; 
import org.springframework.stereotype.Service; 
import javax.crypto.spec.SecretKeySpec; 
import java.time.*; 
import java.util.*;

@Service
public class JwtTokenService {
    private final JwtProperties p;
    private final JwtEncoder encoder;

    public JwtTokenService(JwtProperties p) {
        this.p = p;
        var key = new SecretKeySpec(Base64.getDecoder().decode(p.secret()), "HmacSHA256");
        this.encoder = createJwtEncoder(key);
    }

    private JwtEncoder createJwtEncoder(SecretKeySpec key) {
        try {
            Class<?> immutableSecretClass = Class.forName("org.springframework.security.oauth2.jose.jws.ImmutableSecret");
            Object secret = immutableSecretClass.getDeclaredConstructor(SecretKeySpec.class).newInstance(key);

            Class<?> encoderClass = NimbusJwtEncoder.class;
            for (var constructor : encoderClass.getDeclaredConstructors()) {
                if (constructor.getParameterCount() == 1
                        && constructor.getParameterTypes()[0].isAssignableFrom(secret.getClass())) {
                    constructor.setAccessible(true);
                    return (JwtEncoder) constructor.newInstance(secret);
                }
            }

            throw new IllegalStateException("No compatible NimbusJwtEncoder constructor found for JWT signing key");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to initialize JWT encoder", e);
        }
    }

    public String access(UUID userId, long securityVersion, Set<String> permissions) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer("smart-coffee-api").subject(userId.toString()).issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(p.accessTokenMinutes())))
                .claim("securityVersion", securityVersion).claim("permissions", permissions).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    public Duration refreshTtl() {
        return Duration.ofDays(p.refreshTokenDays());
    }
}
