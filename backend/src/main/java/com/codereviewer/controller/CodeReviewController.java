package com.codereviewer.controller;

import com.codereviewer.dto.CodeReviewRequest;
import com.codereviewer.dto.CodeReviewResponse;
import com.codereviewer.service.CodeReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class CodeReviewController {

    private final CodeReviewService codeReviewService;

    /** Review code pasted directly as text/JSON. */
    @PostMapping("/analyze")
    public ResponseEntity<CodeReviewResponse> analyze(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CodeReviewRequest request) {
        return ResponseEntity.ok(codeReviewService.review(userDetails.getUsername(), request));
    }

    /** Review code uploaded as a .java file. */
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<CodeReviewResponse> upload(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) throws Exception {

        String code = new String(file.getBytes(), StandardCharsets.UTF_8);

        CodeReviewRequest request = new CodeReviewRequest();
        request.setCode(code);
        request.setFileName(file.getOriginalFilename());
        request.setLanguage("java");

        return ResponseEntity.ok(codeReviewService.review(userDetails.getUsername(), request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<CodeReviewResponse>> history(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(codeReviewService.getHistory(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CodeReviewResponse> getOne(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(codeReviewService.getById(userDetails.getUsername(), id));
    }
}
