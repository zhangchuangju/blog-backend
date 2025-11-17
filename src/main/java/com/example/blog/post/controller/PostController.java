package com.example.blog.post.controller;

import com.example.blog.post.dto.PostListItem;
import com.example.blog.post.dto.PostRequest;
import com.example.blog.post.dto.PostResponse;
import com.example.blog.post.service.PostService;
import com.example.blog.user.service.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<Page<PostListItem>> getPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(postService.searchPosts(keyword.trim(), pageable));
        }
        
        return ResponseEntity.ok(postService.getPublishedPosts(pageable));
    }

    @GetMapping("/latest")
    public ResponseEntity<Page<PostListItem>> getLatestPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return ResponseEntity.ok(postService.getLatestPosts(pageable));
    }

    @GetMapping("/popular")
    public ResponseEntity<Page<PostListItem>> getPopularPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return ResponseEntity.ok(postService.getPopularPosts(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable Long id) {
        Long currentUserId = getCurrentUserIdOrNull();
        return ResponseEntity.ok(postService.getPostById(id, currentUserId));
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest request) {
        Long authorId = getCurrentUserId();
        return ResponseEntity.ok(postService.createPost(request, authorId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostRequest request) {
        Long authorId = getCurrentUserId();
        return ResponseEntity.ok(postService.updatePost(id, request, authorId));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<Void> publishPost(@PathVariable Long id) {
        Long authorId = getCurrentUserId();
        postService.publishPost(id, authorId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        Long authorId = getCurrentUserId();
        postService.deletePost(id, authorId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Boolean> toggleLike(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        boolean liked = postService.toggleLike(id, userId);
        return ResponseEntity.ok(liked);
    }

    @GetMapping("/{id}/likes")
    public ResponseEntity<Long> getLikeCount(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostLikeCount(id));
    }

    @GetMapping("/{id}/liked")
    public ResponseEntity<Boolean> hasLiked(@PathVariable Long id) {
        Long userId = getCurrentUserIdOrNull();
        return ResponseEntity.ok(postService.hasUserLiked(id, userId));
    }

    @GetMapping("/my")
    public ResponseEntity<Page<PostListItem>> getMyPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Long authorId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(postService.getUserPosts(authorId, pageable));
    }

    // 获取指定作者已发布的文章列表（分页）
    @GetMapping("/author/{authorId}")
    public ResponseEntity<Page<PostListItem>> getAuthorPosts(
            @PathVariable Long authorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return ResponseEntity.ok(postService.getAuthorPublishedPosts(authorId, pageable));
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

