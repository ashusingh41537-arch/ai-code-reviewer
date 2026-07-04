package com.codereviewer.repository;

import com.codereviewer.entity.CodeReview;
import com.codereviewer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeReviewRepository extends JpaRepository<CodeReview, Long> {
    List<CodeReview> findByUserOrderByCreatedAtDesc(User user);
    List<CodeReview> findByUserIdOrderByCreatedAtDesc(Long userId);
}
