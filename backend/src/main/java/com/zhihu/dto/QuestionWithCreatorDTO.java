package com.zhihu.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QuestionWithCreatorDTO {
    private Long id;
    private String title;
    private String content;
    private String images;
    private Long creatorId;
    private String creatorUsername;
    private Boolean isAnonymous;
    private LocalDateTime createTime;
    private Integer answerCount; // 回答数量
    
    public QuestionWithCreatorDTO(Long id, String title, String content, String images, Long creatorId, String creatorUsername, Boolean isAnonymous, LocalDateTime createTime, Integer answerCount) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.images = images;
        this.creatorId = creatorId;
        this.creatorUsername = isAnonymous != null && isAnonymous ? "匿名用户" : creatorUsername;
        this.isAnonymous = isAnonymous;
        this.createTime = createTime;
        this.answerCount = answerCount != null ? answerCount : 0;
    }
}

