package com.zhihu.service;

import com.zhihu.dto.QuestionWithCreatorDTO;
import com.zhihu.entity.Question;
import com.zhihu.entity.User;
import com.zhihu.repository.QuestionRepository;
import com.zhihu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class QuestionService {
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private com.zhihu.repository.AnswerRepository answerRepository;
    
    public List<QuestionWithCreatorDTO> getAllQuestions() {
        List<Question> questions = questionRepository.findAllByOrderByCreateTimeDesc();
        return questions.stream().map(question -> {
            String creatorUsername = "未知用户";
            Optional<User> userOpt = userRepository.findById(question.getCreatorId());
            if (userOpt.isPresent()) {
                creatorUsername = userOpt.get().getUsername();
            }
            int answerCount = answerRepository.findByQuestionIdOrderByCreateTimeDesc(question.getId()).size();
            return new QuestionWithCreatorDTO(
                question.getId(),
                question.getTitle(),
                question.getContent(),
                question.getImages(),
                question.getCreatorId(),
                creatorUsername,
                question.getIsAnonymous(),
                question.getCreateTime(),
                answerCount
            );
        }).collect(Collectors.toList());
    }
    
    public Optional<Question> getQuestionById(Long id) {
        return questionRepository.findById(id);
    }
    
    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }
    
    public String getCreatorUsername(Long creatorId) {
        Optional<User> userOpt = userRepository.findById(creatorId);
        return userOpt.map(User::getUsername).orElse("未知用户");
    }
    
    public List<QuestionWithCreatorDTO> searchQuestions(String keyword) {
        List<Question> questions = questionRepository.findByTitleContainingOrContentContainingOrderByCreateTimeDesc(keyword, keyword);
        return questions.stream().map(question -> {
            String creatorUsername = "未知用户";
            Optional<User> userOpt = userRepository.findById(question.getCreatorId());
            if (userOpt.isPresent()) {
                creatorUsername = userOpt.get().getUsername();
            }
            int answerCount = answerRepository.findByQuestionIdOrderByCreateTimeDesc(question.getId()).size();
            return new QuestionWithCreatorDTO(
                question.getId(),
                question.getTitle(),
                question.getContent(),
                question.getImages(),
                question.getCreatorId(),
                creatorUsername,
                question.getIsAnonymous(),
                question.getCreateTime(),
                answerCount
            );
        }).collect(Collectors.toList());
    }
    
    public List<QuestionWithCreatorDTO> getQuestionsByUserId(Long userId) {
        List<Question> questions = questionRepository.findByCreatorIdOrderByCreateTimeDesc(userId);
        return questions.stream().map(question -> {
            String creatorUsername = "未知用户";
            Optional<User> userOpt = userRepository.findById(question.getCreatorId());
            if (userOpt.isPresent()) {
                creatorUsername = userOpt.get().getUsername();
            }
            int answerCount = answerRepository.findByQuestionIdOrderByCreateTimeDesc(question.getId()).size();
            return new QuestionWithCreatorDTO(
                question.getId(),
                question.getTitle(),
                question.getContent(),
                question.getImages(),
                question.getCreatorId(),
                creatorUsername,
                question.getIsAnonymous(),
                question.getCreateTime(),
                answerCount
            );
        }).collect(Collectors.toList());
    }
}


