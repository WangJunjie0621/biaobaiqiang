package com.zhihu.repository;

import com.zhihu.entity.LikeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRecordRepository extends JpaRepository<LikeRecord, Long> {
    Optional<LikeRecord> findByUserIdAndAnswerId(Long userId, Long answerId);
    void deleteByUserIdAndAnswerId(Long userId, Long answerId);
    boolean existsByUserIdAndAnswerId(Long userId, Long answerId);
}



