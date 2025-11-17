package com.example.blog.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(max = 64, message = "昵称长度不能超过64个字符")
        String nickname,
        
        @Size(max = 255, message = "头像URL长度不能超过255个字符")
        String avatar,
        
        @Size(max = 500, message = "个人简介长度不能超过500个字符")
        String bio
) {
}

