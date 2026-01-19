package com.zhihu.dto;

import lombok.Data;

@Data
public class AnswerRequest {
    private String content;
    private String images; // 图片URL，多个用逗号分隔
    private Boolean isAnonymous = false;
    private Long questionId;
    private Long creatorId;
}


