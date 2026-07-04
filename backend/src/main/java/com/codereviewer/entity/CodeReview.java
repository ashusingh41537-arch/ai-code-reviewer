package com.codereviewer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "code_reviews")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodeReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "file_name")
    private String fileName;

    @Lob
    @Column(name = "original_code", columnDefinition = "LONGTEXT")
    private String originalCode;

    @Column(length = 30)
    private String language;

    @Lob
    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "complexity_score")
    private Integer complexityScore;

    @Column(name = "quality_score")
    private Integer qualityScore;

    @Lob
    @Column(name = "bugs_json", columnDefinition = "LONGTEXT")
    private String bugsJson;

    @Lob
    @Column(name = "security_issues_json", columnDefinition = "LONGTEXT")
    private String securityIssuesJson;

    @Lob
    @Column(name = "best_practices_json", columnDefinition = "LONGTEXT")
    private String bestPracticesJson;

    @Lob
    @Column(name = "refactored_code", columnDefinition = "LONGTEXT")
    private String refactoredCode;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
