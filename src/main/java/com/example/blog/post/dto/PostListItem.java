package com.example.blog.post.dto;

import java.time.LocalDateTime;

public record PostListItem(
        Long id,
        String title,
        String summary,
        String category,
        String authorName,
        String authorNickname,
        String authorAvatar,
        LocalDateTime createdAt,
        LocalDateTime publishedAt,
        Integer views,
        Long likeCount,
        String[] tags) {
}

