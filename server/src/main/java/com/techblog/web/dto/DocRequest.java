package com.techblog.web.dto;

import java.util.List;

public record DocRequest(
        String title,
        String contentHtml,
        String status,
        Long parentId,
        Integer sortOrder,
        List<String> tags,
        String kind
) {}
