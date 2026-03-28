package com.chris.jwtauthentication.controllers;

import com.chris.jwtauthentication.dto.LoginUserDto;
import com.chris.jwtauthentication.dto.RegisterUserDto;
import com.chris.jwtauthentication.dto.responses.LoginResponse;
import com.chris.jwtauthentication.models.User;
import com.chris.jwtauthentication.services.auth.AuthenticationService;
import com.chris.jwtauthentication.services.auth.RefreshTokenService;
import com.chris.jwtauthentication.services.jwt.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private JwtService jwtService;
    private AuthenticationService authenticationService;
    private RefreshTokenService refreshTokenService;
    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService, RefreshTokenService refreshTokenService){
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/signup")
    public ResponseEntity<User> register(@RequestBody RegisterUserDto registerUserDto){
        User registeredUser = authenticationService.signup(registerUserDto);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginUserDto loginUserDto){
        User authenticatedUser = authenticationService
                .authenticate(loginUserDto);
        String accessToken = jwtService.generateAccessToken(authenticatedUser);
        String refreshToken = refreshTokenService.createAndSaveRefreshToken(authenticatedUser).getToken();
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setAccessToken(accessToken);
        loginResponse.setRefreshToken(refreshToken);
        loginResponse.setAccessTokenExpiresIn(jwtService.getJwtAccessTokenExpiration());
        loginResponse.setUsername(loginUserDto.getEmail());
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody Map<String, String> request){
        String refreshToken = request == null ? null : request.get("refreshToken");

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        boolean revoked = refreshTokenService.revokeAllByRefreshToken(refreshToken);
        if (!revoked) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.noContent().build();
    }
}
