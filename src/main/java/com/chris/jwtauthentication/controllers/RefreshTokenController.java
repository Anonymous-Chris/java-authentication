package com.chris.jwtauthentication.controllers;

import com.chris.jwtauthentication.dto.responses.LoginResponse;
import com.chris.jwtauthentication.models.auth.RefreshToken;
import com.chris.jwtauthentication.services.auth.RefreshTokenService;
import com.chris.jwtauthentication.services.jwt.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/refresh")
public class RefreshTokenController {

    private final UserDetailsService userDetailsService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    public RefreshTokenController(JwtService jwtService, UserDetailsService userDetailsService, RefreshTokenService refreshTokenService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/")
    public ResponseEntity<LoginResponse> refresh(@RequestBody Map<String, String> request) {
        String oldRefreshTokenStr = request == null ? null : request.get("refreshToken");
        if (oldRefreshTokenStr == null || oldRefreshTokenStr.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        String username = jwtService.extractUsername(oldRefreshTokenStr);
        UserDetails user = userDetailsService.loadUserByUsername(username);

        RefreshToken oldToken = refreshTokenService.findByToken(oldRefreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (!jwtService.isRefreshTokenValid(oldRefreshTokenStr, user) ||
                oldToken.isRevoked() ||
                oldToken.getExpiryDate().isBefore(Instant.now())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String newAccessToken = jwtService.generateAccessToken(user);

        LoginResponse response = new LoginResponse();
        response.setAccessToken(newAccessToken);
        // Keep refresh token unchanged; this endpoint only refreshes access tokens.
        // can create new one for banking/admin critical tasks
        response.setRefreshToken(oldRefreshTokenStr);
        response.setAccessTokenExpiresIn(jwtService.getJwtAccessTokenExpiration());
        response.setUsername(username);

        return ResponseEntity.ok(response);
    }
}
