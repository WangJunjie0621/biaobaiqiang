package com.zhihu.controller;

import com.zhihu.dto.LoginRequest;
import com.zhihu.entity.User;
import com.zhihu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody LoginRequest request) {
        try {
            User user = userService.register(request.getUsername(), request.getPassword());
            Map<String, Object> response = new HashMap<>();
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
            response.put("token", "mock_token_" + user.getId());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> user = userService.login(request.getUsername(), request.getPassword());
        if (user.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("userId", user.get().getId());
            response.put("username", user.get().getUsername());
            response.put("token", "mock_token_" + user.get().getId());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(401).body(Map.of("error", "用户名或密码错误"));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("userId", user.get().getId());
            response.put("username", user.get().getUsername());
            response.put("avatar", user.get().getAvatar());
            response.put("bio", user.get().getBio());
            response.put("email", user.get().getEmail());
            response.put("nickname", user.get().getNickname());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            User updatedUser = userService.updateUser(
                id,
                request.get("avatar"),
                request.get("bio"),
                request.get("email"),
                request.get("nickname")
            );
            Map<String, Object> response = new HashMap<>();
            response.put("userId", updatedUser.getId());
            response.put("username", updatedUser.getUsername());
            response.put("avatar", updatedUser.getAvatar());
            response.put("bio", updatedUser.getBio());
            response.put("email", updatedUser.getEmail());
            response.put("nickname", updatedUser.getNickname());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}


