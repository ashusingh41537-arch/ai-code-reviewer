package com.codereviewer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodeReviewResponse {
    private Long id;
    private String fileName;
    private String language;
    private String summary;
    private Integer complexityScore;
    private Integer qualityScore;
    private List<Issue> bugs;
    private List<Issue> securityIssues;
    private List<String> bestPractices;
    private String refactoredCode;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Issue {
        private String title;
        private String description;
        private String severity;   // LOW, MEDIUM, HIGH, CRITICAL
        private Integer line;
        private String suggestion;
    }
}
