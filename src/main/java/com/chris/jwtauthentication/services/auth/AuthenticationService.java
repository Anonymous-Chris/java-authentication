package com.chris.jwtauthentication.services.auth;

import com.chris.jwtauthentication.dto.LoginUserDto;
import com.chris.jwtauthentication.dto.RegisterUserDto;
import com.chris.jwtauthentication.enums.RoleEnum;
import com.chris.jwtauthentication.models.Role;
import com.chris.jwtauthentication.models.User;
import com.chris.jwtauthentication.repositories.RoleRepository;
import com.chris.jwtauthentication.repositories.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final RoleRepository roleRepository;

    public AuthenticationService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.roleRepository = roleRepository;
    }

    //sign up
    public User signup(RegisterUserDto registerUserDto){
        Optional<Role> roleOptional = roleRepository.findByName(RoleEnum.USER);
        if(roleOptional.isEmpty()){
            return null;
        }

        User user = new User();
        user.setEmail(registerUserDto.getEmail());
        user.setFullName(registerUserDto.getName());
        user.setPassword(passwordEncoder.encode(registerUserDto.getPassword()));
        user.setRole(roleOptional.get());
        return userRepository.save(user);
    }

    //login
    public User authenticate(LoginUserDto loginUserDto){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUserDto.getEmail(), loginUserDto.getPassword()));
        return userRepository.findByEmail(loginUserDto.getEmail()).orElseThrow();
    }
}
