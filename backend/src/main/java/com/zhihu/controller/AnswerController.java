package com.zhihu.controller;

import com.zhihu.dto.AnswerRequest;
import com.zhihu.entity.Answer;
import com.zhihu.service.AnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/answers")
@CrossOrigin(origins = "*")
public class AnswerController {
    @Autowired
    private AnswerService answerService;
    
    @PostMapping
    public ResponseEntity<Answer> createAnswer(@RequestBody AnswerRequest request) {
        Answer answer = new Answer();
        answer.setContent(request.getContent());
        answer.setImages(request.getImages());
        answer.setIsAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : false);
        answer.setQuestionId(request.getQuestionId());
        answer.setCreatorId(request.getCreatorId());
        return ResponseEntity.ok(answerService.createAnswer(answer));
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<?> toggleLike(@PathVariable Long id, @RequestParam Long userId) {
        return answerService.toggleLike(id, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnswer(@PathVariable Long id) {
        answerService.deleteAnswer(id);
        return ResponseEntity.noContent().build();
    }
}


