package com.zhihu.service;

import com.zhihu.entity.User;
import com.zhihu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    public Optional<User> login(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        return user.filter(value -> value.getPassword().equals(password));
    }
    
    public User register(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        return userRepository.save(user);
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public User updateUser(Long id, String avatar, String bio, String email, String nickname) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (avatar != null) {
                user.setAvatar(avatar);
            }
            if (bio != null) {
                user.setBio(bio);
            }
            if (email != null) {
                user.setEmail(email);
            }
            if (nickname != null) {
                user.setNickname(nickname);
            }
            return userRepository.save(user);
        }
        throw new IllegalArgumentException("用户不存在");
    }
}


