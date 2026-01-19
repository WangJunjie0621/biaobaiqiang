package com.zhihu.controller;

import com.zhihu.dto.AnswerWithCreatorDTO;
import com.zhihu.dto.QuestionDetailResponse;
import com.zhihu.dto.QuestionRequest;
import com.zhihu.dto.QuestionWithCreatorDTO;
import com.zhihu.entity.Answer;
import com.zhihu.entity.Question;
import com.zhihu.service.AnswerService;
import com.zhihu.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*")
public class QuestionController {
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private AnswerService answerService;
    
    @GetMapping
    public ResponseEntity<List<QuestionWithCreatorDTO>> getAllQuestions() {
        return ResponseEntity.ok(questionService.getAllQuestions());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getQuestionById(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        return questionService.getQuestionById(id)
                .map(question -> {
                    String creatorUsername = question.getIsAnonymous() != null && question.getIsAnonymous() 
                        ? "匿名用户" 
                        : questionService.getCreatorUsername(question.getCreatorId());
                    List<AnswerWithCreatorDTO> answers = answerService.getAnswersWithCreatorByQuestionId(id, userId);
                    return ResponseEntity.ok(new QuestionDetailResponse(question, creatorUsername, answers));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Question> createQuestion(@RequestBody QuestionRequest request) {
        Question question = new Question();
        question.setTitle(request.getTitle());
        question.setContent(request.getContent());
        question.setImages(request.getImages());
        question.setIsAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : false);
        question.setCreatorId(request.getCreatorId());
        return ResponseEntity.ok(questionService.createQuestion(question));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        // 先删除该问题下的所有回答，再删除问题本身
        answerService.deleteAnswersByQuestionId(id);
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<QuestionWithCreatorDTO>> searchQuestions(@RequestParam String keyword) {
        return ResponseEntity.ok(questionService.searchQuestions(keyword));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<QuestionWithCreatorDTO>> getQuestionsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(questionService.getQuestionsByUserId(userId));
    }
}


