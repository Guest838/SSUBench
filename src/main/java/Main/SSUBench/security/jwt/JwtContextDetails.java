package Main.SSUBench.security.jwt;

import io.jsonwebtoken.Claims;

public record JwtContextDetails(String rawToken, Claims claims) implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
}