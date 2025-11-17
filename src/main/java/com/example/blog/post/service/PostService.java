package com.example.blog.post.service;

import com.example.blog.post.dto.PostListItem;
import com.example.blog.post.dto.PostRequest;
import com.example.blog.post.dto.PostResponse;
import com.example.blog.post.model.Post;
import com.example.blog.post.repository.PostRepository;
import com.example.blog.post.repository.PostLikeRepository;
import com.example.blog.user.model.User;
import com.example.blog.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostLikeRepository postLikeRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository,
            PostLikeRepository postLikeRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.postLikeRepository = postLikeRepository;
    }

    public Page<PostListItem> getPublishedPosts(Pageable pageable) {
        return postRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED", pageable)
                .map(this::toListItem);
    }

    public Page<PostListItem> getLatestPosts(Pageable pageable) {
        return postRepository.findLatestPublishedPosts(pageable)
                .map(this::toListItem);
    }

    public Page<PostListItem> getPopularPosts(Pageable pageable) {
        return postRepository.findPopularPublishedPosts(pageable)
                .map(this::toListItem);
    }

    public Page<PostListItem> searchPosts(String keyword, Pageable pageable) {
        if (!StringUtils.hasText(keyword)) {
            return getPublishedPosts(pageable);
        }
        return postRepository.searchPublishedPosts(keyword, pageable)
                .map(this::toListItem);
    }

    public Page<PostListItem> getUserPosts(Long userId, Pageable pageable) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toListItem);
    }

    // 获取作者已发布的文章列表（分页）
    public Page<PostListItem> getAuthorPublishedPosts(Long authorId, Pageable pageable) {
        return postRepository.findByAuthorIdAndStatusOrderByPublishedAtDesc(authorId, "PUBLISHED", pageable)
                .map(this::toListItem);
    }

    @Transactional
    public PostResponse getPostById(Long id, Long currentUserId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在"));
        
        // 只有已发布的文档或作者本人可以查看
        if (!post.isPublished()) {
            if (currentUserId == null || !post.getAuthor().getId().equals(currentUserId)) {
                throw new IllegalStateException("无权访问此文档");
            }
        } else {
            // 只有已发布的文档才增加浏览数，且作者本人查看不增加
            if (currentUserId == null || !post.getAuthor().getId().equals(currentUserId)) {
                post.setViews((post.getViews() == null ? 0 : post.getViews()) + 1);
                postRepository.save(post);
            }
        }
        
        return toResponse(post);
    }

    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        Assert.notNull(userId, "用户ID不能为空");
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        return postLikeRepository.findByPostAndUser(post, user)
                .map(existing -> {
                    postLikeRepository.delete(existing);
                    return false; // 取消点赞
                })
                .orElseGet(() -> {
                    com.example.blog.post.model.PostLike like = new com.example.blog.post.model.PostLike();
                    like.setPost(post);
                    like.setUser(user);
                    postLikeRepository.save(like);
                    return true; // 点赞成功
                });
    }

    public long getPostLikeCount(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在"));
        return postLikeRepository.countByPost(post);
    }

    public boolean hasUserLiked(Long postId, Long userId) {
        if (userId == null) {
            return false;
        }
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        return postLikeRepository.findByPostAndUser(post, user).isPresent();
    }

    @Transactional
    public PostResponse createPost(PostRequest request, Long authorId) {
        Assert.notNull(request, "请求不能为空");
        
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        Post post = new Post();
        post.setTitle(request.title());
        post.setSummary(request.summary());
        post.setContent(request.content());
        post.setAuthor(author);
        post.setStatus("DRAFT"); // 默认草稿
        post.setCategory(StringUtils.hasText(request.category()) ? request.category() : "其他");
        post.setTags(StringUtils.hasText(request.tags()) ? request.tags() : null);
        
        post = postRepository.save(post);
        return toResponse(post);
    }

    @Transactional
    public PostResponse updatePost(Long id, PostRequest request, Long authorId) {
        Assert.notNull(request, "请求不能为空");
        
        Post post = postRepository.findByIdAndAuthorId(id, authorId)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在或无权限"));
        
        post.setTitle(request.title());
        post.setSummary(request.summary());
        post.setContent(request.content());
        post.setCategory(StringUtils.hasText(request.category()) ? request.category() : post.getCategory());
        post.setTags(StringUtils.hasText(request.tags()) ? request.tags() : post.getTags());
        
        post = postRepository.save(post);
        return toResponse(post);
    }

    @Transactional
    public void publishPost(Long id, Long authorId) {
        Post post = postRepository.findByIdAndAuthorId(id, authorId)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在或无权限"));
        
        post.setStatus("PUBLISHED");
        if (post.getPublishedAt() == null) {
            post.setPublishedAt(java.time.LocalDateTime.now());
        }
        postRepository.save(post);
    }

    @Transactional
    public void deletePost(Long id, Long authorId) {
        Post post = postRepository.findByIdAndAuthorId(id, authorId)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在或无权限"));
        
        postRepository.delete(post);
    }

    private PostListItem toListItem(Post post) {
        String[] tagsArray = new String[]{};
        if (StringUtils.hasText(post.getTags())) {
            tagsArray = post.getTags().split(",");
            // 去除空格
            for (int i = 0; i < tagsArray.length; i++) {
                tagsArray[i] = tagsArray[i].trim();
            }
        }

        long likeCount = postLikeRepository.countByPost(post);

        return new PostListItem(
                post.getId(),
                post.getTitle(),
                post.getSummary(),
                StringUtils.hasText(post.getCategory()) ? post.getCategory() : "其他",
                post.getAuthor().getUsername(),
                post.getAuthor().getNickname(),
                post.getAuthor().getAvatar(),
                post.getCreatedAt(),
                post.getPublishedAt(),
                post.getViews() != null ? post.getViews() : 0,
                likeCount,
                tagsArray
        );
    }

    private PostResponse toResponse(Post post) {
        String[] tagsArray = new String[]{};
        if (StringUtils.hasText(post.getTags())) {
            tagsArray = post.getTags().split(",");
            // 去除空格
            for (int i = 0; i < tagsArray.length; i++) {
                tagsArray[i] = tagsArray[i].trim();
            }
        }
        
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getSummary(),
                post.getContent(),
                StringUtils.hasText(post.getCategory()) ? post.getCategory() : "其他",
                post.getStatus(),
                post.getAuthor().getId(),
                post.getAuthor().getUsername(),
                post.getAuthor().getNickname(),
                post.getAuthor().getAvatar(),
                post.getAuthor().getBio(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getPublishedAt(),
                post.getViews() != null ? post.getViews() : 0,
                postLikeRepository.countByPost(post),
                tagsArray
        );
    }
}

