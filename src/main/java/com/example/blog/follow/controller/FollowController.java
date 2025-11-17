package com.example.blog.follow.controller;

import com.example.blog.follow.service.FollowService;
import com.example.blog.post.dto.PostListItem;
import com.example.blog.post.model.Post;
import com.example.blog.user.model.User;
import com.example.blog.user.service.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/follows")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    // 关注/取消关注
    @PostMapping("/toggle")
    public ResponseEntity<Map<String, Object>> toggleFollow(
            @RequestParam String type, // USER 或 POST
            @RequestParam Long id) {
        Long followerId = getCurrentUserId();
        boolean isFollowing = followService.toggleFollow(followerId, type, id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("isFollowing", isFollowing);
        response.put("message", isFollowing ? "关注成功" : "取消关注成功");
        return ResponseEntity.ok(response);
    }

    // 检查是否已关注
    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkFollow(
            @RequestParam String type,
            @RequestParam Long id) {
        Long followerId = getCurrentUserIdOrNull();
        boolean isFollowing = followerId != null && 
                followService.isFollowing(followerId, type, id);
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("isFollowing", isFollowing);
        return ResponseEntity.ok(response);
    }

    // 获取我关注的作者列表
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getFollowedUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long followerId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(followService.getFollowedUsers(followerId, pageable));
    }

    // 获取我关注的文章列表
    @GetMapping("/posts")
    public ResponseEntity<Page<PostListItem>> getFollowedPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long followerId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Post> posts = followService.getFollowedPosts(followerId, pageable);
        
        // 转换为PostListItem（包含点赞数）
        Page<PostListItem> result = posts.map(post -> {
            String[] tagsArray = new String[]{};
            if (post.getTags() != null && !post.getTags().trim().isEmpty()) {
                tagsArray = post.getTags().split(",");
                for (int i = 0; i < tagsArray.length; i++) {
                    tagsArray[i] = tagsArray[i].trim();
                }
            }
            
            return new PostListItem(
                    post.getId(),
                    post.getTitle(),
                    post.getSummary(),
                    post.getCategory() != null ? post.getCategory() : "其他",
                    post.getAuthor().getUsername(),
                    post.getAuthor().getNickname(),
                    post.getAuthor().getAvatar(),
                    post.getCreatedAt(),
                    post.getPublishedAt(),
                    post.getViews() != null ? post.getViews() : 0,
                    0L, // 关注列表暂时不统计点赞总数，前端可以只用浏览量
                    tagsArray
            );
        });
        
        return ResponseEntity.ok(result);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            throw new IllegalStateException("未登录");
        }
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUser().getId();
    }

    private Long getCurrentUserIdOrNull() {
        try {
            return getCurrentUserId();
        } catch (IllegalStateException e) {
            return null;
        }
    }
}

