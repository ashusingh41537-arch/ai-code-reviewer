package com.codereviewer.service;

import com.codereviewer.dto.CodeReviewRequest;
import com.codereviewer.dto.CodeReviewResponse;
import com.codereviewer.entity.CodeReview;
import com.codereviewer.entity.User;
import com.codereviewer.repository.CodeReviewRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CodeReviewService {

    private final OpenAIService openAIService;
    private final CodeReviewRepository codeReviewRepository;
    private final UserService userService;
    private final ObjectMapper mapper = new ObjectMapper();

    public CodeReviewResponse review(String username, CodeReviewRequest request) {
        User user = userService.getByUsername(username);

        OpenAIService.ReviewResult result = openAIService.reviewCode(
                request.getCode(),
                request.getLanguage() == null ? "java" : request.getLanguage()
        );

        CodeReview entity = CodeReview.builder()
                .user(user)
                .fileName(request.getFileName())
                .originalCode(request.getCode())
                .language(request.getLanguage())
                .summary(result.summary)
                .complexityScore(result.complexityScore)
                .qualityScore(result.qualityScore)
                .bugsJson(result.bugsJson)
                .securityIssuesJson(result.securityIssuesJson)
                .bestPracticesJson(result.bestPracticesJson)
                .refactoredCode(result.refactoredCode)
                .build();

        codeReviewRepository.save(entity);

        return toResponse(entity);
    }

    public List<CodeReviewResponse> getHistory(String username) {
        User user = userService.getByUsername(username);
        return codeReviewRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CodeReviewResponse getById(String username, Long id) {
        User user = userService.getByUsername(username);
        CodeReview review = codeReviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Not authorized to view this review");
        }

        return toResponse(review);
    }

    private CodeReviewResponse toResponse(CodeReview entity) {
        try {
            List<CodeReviewResponse.Issue> bugs = mapper.readValue(
                    entity.getBugsJson() == null ? "[]" : entity.getBugsJson(),
                    mapper.getTypeFactory().constructCollectionType(List.class, CodeReviewResponse.Issue.class));

            List<CodeReviewResponse.Issue> security = mapper.readValue(
                    entity.getSecurityIssuesJson() == null ? "[]" : entity.getSecurityIssuesJson(),
                    mapper.getTypeFactory().constructCollectionType(List.class, CodeReviewResponse.Issue.class));

            List<String> bestPractices = mapper.readValue(
                    entity.getBestPracticesJson() == null ? "[]" : entity.getBestPracticesJson(),
                    mapper.getTypeFactory().constructCollectionType(List.class, String.class));

            return CodeReviewResponse.builder()
                    .id(entity.getId())
                    .fileName(entity.getFileName())
                    .language(entity.getLanguage())
                    .summary(entity.getSummary())
                    .complexityScore(entity.getComplexityScore())
                    .qualityScore(entity.getQualityScore())
                    .bugs(bugs)
                    .securityIssues(security)
                    .bestPractices(bestPractices)
                    .refactoredCode(entity.getRefactoredCode())
                    .createdAt(entity.getCreatedAt())
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse stored review data", e);
        }
    }
}
