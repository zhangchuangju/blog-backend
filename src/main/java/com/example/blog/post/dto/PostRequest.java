package com.example.blog.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequest(
        @NotBlank(message = "标题不能为空")
        @Size(max = 200, message = "标题长度不能超过200个字符")
        String title,
        
        String category,
        
        String summary,
        
        @NotBlank(message = "内容不能为空")
        String content,
        
        String tags) {
}



