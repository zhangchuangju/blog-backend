package com.example.blog.post.dto;

import java.time.LocalDateTime;

public record PostResponse(
        Long id,
        String title,
        String summary,
        String content,
        String category,
        String status,
        Long authorId,
        String authorName,
        String authorNickname,
        String authorAvatar,
        String authorBio,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime publishedAt,
        Integer views,
        Long likeCount,
        String[] tags) {
}

