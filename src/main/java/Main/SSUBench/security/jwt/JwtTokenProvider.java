package Main.SSUBench.security.jwt;

import Main.SSUBench.exception_handler.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.lang.Assert;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.Set;

@Service
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final Clock clock;
    private final long expirationMs;

    public JwtTokenProvider(
            @Value("${security.jwt.token.secret-key}") String secret,
            @Value("${jwt.expiration-ms:1800000}") long expirationMs) {

        this.expirationMs = expirationMs;
        this.clock = Clock.systemUTC();
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

    }

    public String generateToken(String username, Set<String> roles, Long userId) {
        if (username == null || username.isEmpty())
        {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Имя пользователя не может быть пустым");
        }


        Instant now = clock.instant();

        return Jwts.builder()
                .subject(username)
                .claim("id", userId)
                .claim("roles", roles)
                .claim("type", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMs)))
                .signWith(secretKey)
                .compact();
    }
    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}