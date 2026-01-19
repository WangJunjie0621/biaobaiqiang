package com.zhihu.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AnswerWithCreatorDTO {
    private Long id;
    private String content;
    private String images;
    private Long questionId;
    private Long creatorId;
    private String creatorUsername;
    private Boolean isAnonymous; // 是否匿名回复
    private Integer likeCount;
    private LocalDateTime createTime;
    private Boolean isLiked; // 当前用户是否已点赞
    
    public AnswerWithCreatorDTO(Long id, String content, String images, Long questionId, Long creatorId, 
                               String creatorUsername, Boolean isAnonymous, Integer likeCount, LocalDateTime createTime, Boolean isLiked) {
        this.id = id;
        this.content = content;
        this.images = images;
        this.questionId = questionId;
        this.creatorId = creatorId;
        this.creatorUsername = isAnonymous != null && isAnonymous ? "匿名用户" : creatorUsername;
        this.isAnonymous = isAnonymous != null ? isAnonymous : false;
        this.likeCount = likeCount;
        this.createTime = createTime;
        this.isLiked = isLiked;
    }
}

