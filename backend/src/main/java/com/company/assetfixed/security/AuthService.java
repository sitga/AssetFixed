package com.company.assetfixed.security;

import com.company.assetfixed.security.dto.LoginRequest;
import com.company.assetfixed.security.dto.LoginResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final long expireMinutes;

  public AuthService(
    AuthenticationManager authenticationManager,
    JwtService jwtService,
    @org.springframework.beans.factory.annotation.Value("${app.security.jwt.expire-minutes:720}") long expireMinutes
  ) {
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
    this.expireMinutes = expireMinutes;
  }

  public LoginResponse login(LoginRequest request) {
    Authentication auth = authenticationManager.authenticate(
      new UsernamePasswordAuthenticationToken(request.username(), request.password())
    );
    UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
    String token = jwtService.generateToken(principal);
    return new LoginResponse(token, "Bearer", expireMinutes);
  }
}
