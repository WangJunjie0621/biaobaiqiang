package com.zhihu.dto;

import com.zhihu.entity.Question;
import lombok.Data;

import java.util.List;

@Data
public class QuestionDetailResponse {
    private Question question;
    private String creatorUsername;
    private List<AnswerWithCreatorDTO> answers;
    
    public QuestionDetailResponse(Question question, String creatorUsername, List<AnswerWithCreatorDTO> answers) {
        this.question = question;
        this.creatorUsername = creatorUsername;
        this.answers = answers;
    }
}


