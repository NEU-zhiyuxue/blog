package com.techblog.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(
        @NotBlank String authorName,
        @NotBlank String content
) {}
