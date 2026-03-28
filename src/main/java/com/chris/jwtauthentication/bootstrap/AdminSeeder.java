package com.chris.jwtauthentication.bootstrap;

import com.chris.jwtauthentication.dto.RegisterUserDto;
import com.chris.jwtauthentication.enums.RoleEnum;
import com.chris.jwtauthentication.models.Role;
import com.chris.jwtauthentication.models.User;
import com.chris.jwtauthentication.repositories.RoleRepository;
import com.chris.jwtauthentication.repositories.UserRepository;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AdminSeeder implements ApplicationListener<ContextRefreshedEvent> {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AdminSeeder(RoleRepository roleRepository, UserRepository userRepository,PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private void createSuperAdministrator(){
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setEmail("admin@gmail.com");
        registerUserDto.setPassword("admin");
        registerUserDto.setName("Super Admin");

        Optional<Role> optionalRole = roleRepository.findByName(RoleEnum.SUPERADMIN);
        Optional<User> optionalUser = userRepository.findByEmail(registerUserDto.getEmail());

        //for this to pass, we need to have roles already so added @Order in RoleSeeder and AdminSeeder
        if(optionalRole.isEmpty() || optionalUser.isPresent()){
            return;
        }
        var user = new User();
        user.setFullName(registerUserDto.getName());
        user.setEmail(registerUserDto.getEmail());
        user.setPassword(passwordEncoder.encode(registerUserDto.getPassword()));
        user.setRole(optionalRole.get());
        userRepository.saveAndFlush(user);
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        this.createSuperAdministrator();
    }

    @Override
    public boolean supportsAsyncExecution() {
        return ApplicationListener.super.supportsAsyncExecution();
    }
}
