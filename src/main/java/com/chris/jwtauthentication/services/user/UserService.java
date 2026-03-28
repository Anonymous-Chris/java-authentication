package com.chris.jwtauthentication.services.user;

import com.chris.jwtauthentication.dto.RegisterUserDto;
import com.chris.jwtauthentication.enums.RoleEnum;
import com.chris.jwtauthentication.models.Role;
import com.chris.jwtauthentication.models.User;
import com.chris.jwtauthentication.repositories.RoleRepository;
import com.chris.jwtauthentication.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder =passwordEncoder;
    }

    public List<User> getAllUsers(){
        List<User> users=new ArrayList<>();
        userRepository.findAll().forEach(user->users.add(user));
        return users;
    }

    public User createAdministrator(RegisterUserDto registerUserDto){
        Optional<Role> optionalRole = roleRepository.findByName(RoleEnum.ADMIN);
        if(optionalRole.isEmpty()){
            return null;
        }
        var user = new User();
        user.setFullName(registerUserDto.getName());
        user.setPassword(passwordEncoder.encode(registerUserDto.getPassword()));
        user.setEmail(registerUserDto.getEmail());
        user.setRole(optionalRole.get());
        return userRepository.save(user);
    }
}
