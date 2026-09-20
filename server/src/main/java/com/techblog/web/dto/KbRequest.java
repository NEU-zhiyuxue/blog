package com.techblog.web.dto;

public record KbRequest(
        String title,
        String description,
        String visibility,
        Integer sortOrder
) {}
