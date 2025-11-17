package com.example.blog.auth.dto;

public record UserInfo(
        Long id,
        String username,
        String nickname,
        String role,
        String email,
        String avatar
) {
}




