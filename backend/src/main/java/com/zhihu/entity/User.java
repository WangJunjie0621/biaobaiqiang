package com.zhihu.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Column(name = "avatar", columnDefinition = "VARCHAR(500)")
    private String avatar; // 头像URL
    
    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio; // 个人简介
    
    @Column(name = "email", columnDefinition = "VARCHAR(100)")
    private String email; // 邮箱
    
    @Column(name = "nickname", columnDefinition = "VARCHAR(50)")
    private String nickname; // 昵称
}


