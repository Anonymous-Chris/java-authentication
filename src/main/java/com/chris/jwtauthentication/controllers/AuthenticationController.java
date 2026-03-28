package com.chris.jwtauthentication.controllers;

import com.chris.jwtauthentication.dto.LoginUserDto;
import com.chris.jwtauthentication.dto.RegisterUserDto;
import com.chris.jwtauthentication.dto.responses.LoginResponse;
import com.chris.jwtauthentication.models.User;
import com.chris.jwtauthentication.services.auth.AuthenticationService;
import com.chris.jwtauthentication.services.jwt.JwtService;
import io.jsonwebtoken.Jwt;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private JwtService jwtService;
    private AuthenticationService authenticationService;
    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService){
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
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
        String jwt = jwtService.generateToken(authenticatedUser);
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwt);
        loginResponse.setExpiresIn(jwtService.getExpirationTime());
        loginResponse.setUsername(loginResponse.getUsername());
        return ResponseEntity.ok(loginResponse);
    }
}
