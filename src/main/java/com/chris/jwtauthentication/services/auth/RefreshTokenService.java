package com.chris.jwtauthentication.services.auth;

import com.chris.jwtauthentication.models.User;
import com.chris.jwtauthentication.models.auth.RefreshToken;
import com.chris.jwtauthentication.repositories.auth.RefreshTokenRepository;
import com.chris.jwtauthentication.services.jwt.JwtService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class RefreshTokenService {
    private JwtService jwtService;
    private RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(JwtService jwtService, RefreshTokenRepository refreshTokenRepository) {
        this.jwtService = jwtService;
        this.refreshTokenRepository =refreshTokenRepository;
    }

    public RefreshToken createAndSaveRefreshToken(UserDetails user){
        String token = jwtService.generateRefreshToken(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setUser((User)user);
        refreshToken.setRevoked(false);
        refreshToken.setExpiryDate(Instant.now().plusMillis(jwtService.getJwtRefreshTokenExpiration()));
        return refreshTokenRepository.save(refreshToken);
    }

    public boolean isValid(String token) {
        RefreshToken rt = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        return !rt.isRevoked() && rt.getExpiryDate().isAfter(Instant.now());
    }

    public RefreshToken rotateRefreshToken(RefreshToken oldToken, UserDetails user) {
        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);

        return createAndSaveRefreshToken(user);
    }
    public Optional<RefreshToken> findByToken(String token){
        return refreshTokenRepository.findByToken(token);
    }
    public List<RefreshToken> findAllByUser(User user){
        return refreshTokenRepository.findAllByUser(user);
    }

    public RefreshToken save(RefreshToken refreshToken){
        return refreshTokenRepository.save(refreshToken);
    }

    public boolean revokeRefreshToken(String token) {
        Optional<RefreshToken> refreshTokenOptional = refreshTokenRepository.findByToken(token);
        if (refreshTokenOptional.isEmpty()) {
            return false;
        }

        RefreshToken refreshToken = refreshTokenOptional.get();
        if (refreshToken.isRevoked()) {
            return true;
        }

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        return true;
    }

    public boolean revokeAllByRefreshToken(String token) {
        Optional<RefreshToken> refreshTokenOptional = refreshTokenRepository.findByToken(token);
        if (refreshTokenOptional.isEmpty()) {
            return false;
        }

        User user = refreshTokenOptional.get().getUser();
        List<RefreshToken> userRefreshTokens = refreshTokenRepository.findAllByUser(user);

        for (RefreshToken refreshToken : userRefreshTokens) {
            refreshToken.setRevoked(true);
        }

        refreshTokenRepository.saveAll(userRefreshTokens);
        return true;
    }
}
