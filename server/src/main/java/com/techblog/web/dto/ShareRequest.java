package com.techblog.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ShareRequest(
        @NotBlank String duration
) {}
