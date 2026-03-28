package com.chris.jwtauthentication.services.user;

import com.chris.jwtauthentication.models.User;
import com.chris.jwtauthentication.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers(){
        List<User> users=new ArrayList<>();
        userRepository.findAll().forEach(user->users.add(user));
        return users;
    }
}
