package com.zhihu.repository;

import com.zhihu.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findAllByOrderByCreateTimeDesc();
    List<Question> findByTitleContainingOrContentContainingOrderByCreateTimeDesc(String title, String content);
    List<Question> findByCreatorIdOrderByCreateTimeDesc(Long creatorId);
}


