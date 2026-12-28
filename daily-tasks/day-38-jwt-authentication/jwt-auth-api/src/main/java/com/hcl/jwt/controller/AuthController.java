package com.hcl.jwt.controller;

import com.hcl.jwt.security.JwtService;
import com.hcl.jwt.security.TokenRevocationService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record LoginRequest(String username, String password) {}
    public record RefreshRequest(String refreshToken) {}
    public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresInSeconds) {}

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final TokenRevocationService revocationService;

    public AuthController(
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtService jwtService,
            TokenRevocationService revocationService
    ) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.revocationService = revocationService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        List<String> roles = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        String access = jwtService.generateAccessToken(auth.getName(), roles);
        String refresh = jwtService.generateRefreshToken(auth.getName());
        return ResponseEntity.ok(new TokenResponse(access, refresh, "Bearer", jwtService.getAccessExpirationSeconds()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest request) {
        if (request.refreshToken() == null || revocationService.isRevoked(request.refreshToken())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Refresh token revoked or missing"));
        }
        try {
            Claims claims = jwtService.parseAndValidate(request.refreshToken());
            if (!"REFRESH".equals(claims.get("type", String.class))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not a refresh token"));
            }
            UserDetails user = userDetailsService.loadUserByUsername(claims.getSubject());
            List<String> roles = user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            String newAccess = jwtService.generateAccessToken(user.getUsername(), roles);
            return ResponseEntity.ok(new TokenResponse(newAccess, request.refreshToken(), "Bearer", jwtService.getAccessExpirationSeconds()));
        } catch (JwtException ex) {
            return ResponseEntity.status(HttpServletResponseStatus.UNAUTHORIZED).body(Map.of("error", "Invalid or expired refresh token"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) RefreshRequest refreshRequest
    ) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            revocationService.revoke(authHeader.substring(7));
        }
        if (refreshRequest != null && refreshRequest.refreshToken() != null) {
            revocationService.revoke(refreshRequest.refreshToken());
        }
        return ResponseEntity.ok(Map.of("message", "Logged out and tokens revoked"));
    }

    private static final class HttpServletResponseStatus {
        static final int UNAUTHORIZED = 401;
    }
}
