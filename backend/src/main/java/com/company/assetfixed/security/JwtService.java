package com.company.assetfixed.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final Key signingKey;
  private final long expireMinutes;

  public JwtService(
    @Value("${app.security.jwt.secret}") String secret,
    @Value("${app.security.jwt.expire-minutes:720}") long expireMinutes
  ) {
    this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.expireMinutes = expireMinutes;
  }

  public String generateToken(UserPrincipal principal) {
    Instant now = Instant.now();
    Instant expiry = now.plusSeconds(expireMinutes * 60);
    return Jwts.builder()
      .setSubject(principal.getUsername())
      .claim("uid", principal.getId())
      .claim("dept", principal.getDepartmentId())
      .claim("perms", principal.getPermissions())
      .setIssuedAt(Date.from(now))
      .setExpiration(Date.from(expiry))
      .signWith(signingKey, SignatureAlgorithm.HS256)
      .compact();
  }

  public JwtUser parseToken(String token) {
    Claims claims = Jwts.parserBuilder()
      .setSigningKey(signingKey)
      .build()
      .parseClaimsJws(token)
      .getBody();
    Long uid = claims.get("uid", Long.class);
    Long dept = claims.get("dept", Long.class);
    @SuppressWarnings("unchecked")
    List<String> perms = claims.get("perms", List.class);
    return new JwtUser(uid, claims.getSubject(), dept, perms);
  }

  public record JwtUser(Long id, String username, Long departmentId, List<String> permissions) {}
}
