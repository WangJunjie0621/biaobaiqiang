package com.zhihu.repository;

import com.zhihu.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByQuestionIdOrderByCreateTimeDesc(Long questionId);

    @Modifying
    void deleteByQuestionId(Long questionId);
}


