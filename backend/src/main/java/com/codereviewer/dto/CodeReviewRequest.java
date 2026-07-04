package com.codereviewer.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CodeReviewRequest {

    @NotBlank(message = "Code is required")
    private String code;

    private String fileName;

    private String language = "java";
}
