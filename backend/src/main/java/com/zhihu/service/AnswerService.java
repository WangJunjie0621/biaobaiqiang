package com.zhihu.service;

import com.zhihu.dto.AnswerWithCreatorDTO;
import com.zhihu.entity.Answer;
import com.zhihu.entity.LikeRecord;
import com.zhihu.entity.User;
import com.zhihu.repository.AnswerRepository;
import com.zhihu.repository.LikeRecordRepository;
import com.zhihu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AnswerService {
    @Autowired
    private AnswerRepository answerRepository;
    
    @Autowired
    private LikeRecordRepository likeRecordRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public List<Answer> getAnswersByQuestionId(Long questionId) {
        return answerRepository.findByQuestionIdOrderByCreateTimeDesc(questionId);
    }
    
    public List<AnswerWithCreatorDTO> getAnswersWithCreatorByQuestionId(Long questionId, Long currentUserId) {
        List<Answer> answers = answerRepository.findByQuestionIdOrderByCreateTimeDesc(questionId);
        return answers.stream().map(answer -> {
            String creatorUsername = "未知用户";
            Optional<User> userOpt = userRepository.findById(answer.getCreatorId());
            if (userOpt.isPresent()) {
                creatorUsername = userOpt.get().getUsername();
            }
            
            Boolean isLiked = false;
            if (currentUserId != null) {
                isLiked = likeRecordRepository.existsByUserIdAndAnswerId(currentUserId, answer.getId());
            }
            
            return new AnswerWithCreatorDTO(
                answer.getId(),
                answer.getContent(),
                answer.getImages(),
                answer.getQuestionId(),
                answer.getCreatorId(),
                creatorUsername,
                answer.getIsAnonymous() != null ? answer.getIsAnonymous() : false,
                answer.getLikeCount(),
                answer.getCreateTime(),
                isLiked
            );
        }).collect(Collectors.toList());
    }
    
    public Answer createAnswer(Answer answer) {
        return answerRepository.save(answer);
    }
    
    @Transactional
    public Optional<Map<String, Object>> toggleLike(Long answerId, Long userId) {
        Optional<Answer> answerOpt = answerRepository.findById(answerId);
        if (!answerOpt.isPresent()) {
            return Optional.empty();
        }
        
        Answer answer = answerOpt.get();
        Optional<LikeRecord> likeRecordOpt = likeRecordRepository.findByUserIdAndAnswerId(userId, answerId);
        boolean wasLiked = likeRecordOpt.isPresent();
        
        if (wasLiked) {
            // 已点赞，取消点赞
            likeRecordRepository.deleteByUserIdAndAnswerId(userId, answerId);
            answer.setLikeCount(Math.max(0, answer.getLikeCount() - 1));
        } else {
            // 未点赞，添加点赞
            LikeRecord likeRecord = new LikeRecord();
            likeRecord.setUserId(userId);
            likeRecord.setAnswerId(answerId);
            likeRecordRepository.save(likeRecord);
            answer.setLikeCount(answer.getLikeCount() + 1);
        }
        
        answerRepository.save(answer);
        
        Map<String, Object> result = new HashMap<>();
        result.put("likeCount", answer.getLikeCount());
        result.put("isLiked", !wasLiked); // 操作后的状态
        
        return Optional.of(result);
    }

    @Transactional
    public void deleteAnswer(Long id) {
        // 删除该回答的所有点赞记录
        List<LikeRecord> likeRecords = likeRecordRepository.findAll().stream()
            .filter(lr -> lr.getAnswerId().equals(id))
            .collect(Collectors.toList());
        if (!likeRecords.isEmpty()) {
            likeRecordRepository.deleteAll(likeRecords);
        }
        answerRepository.deleteById(id);
    }

    @Transactional
    public void deleteAnswersByQuestionId(Long questionId) {
        List<Answer> answers = answerRepository.findByQuestionIdOrderByCreateTimeDesc(questionId);
        for (Answer answer : answers) {
            List<LikeRecord> likeRecords = likeRecordRepository.findAll().stream()
                .filter(lr -> lr.getAnswerId().equals(answer.getId()))
                .collect(Collectors.toList());
            if (!likeRecords.isEmpty()) {
                likeRecordRepository.deleteAll(likeRecords);
            }
        }
        answerRepository.deleteByQuestionId(questionId);
    }
}


