package com.zhihu.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "like_records", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "answer_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LikeRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "answer_id", nullable = false)
    private Long answerId;
}



