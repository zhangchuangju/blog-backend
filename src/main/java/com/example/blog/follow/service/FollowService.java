package com.example.blog.follow.service;

import com.example.blog.follow.model.Follow;
import com.example.blog.follow.repository.FollowRepository;
import com.example.blog.post.model.Post;
import com.example.blog.post.repository.PostRepository;
import com.example.blog.user.model.User;
import com.example.blog.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    public FollowService(FollowRepository followRepository, UserRepository userRepository, PostRepository postRepository) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }

    // 关注/取消关注
    @Transactional
    public boolean toggleFollow(Long followerId, String followingType, Long followingId) {
        // 检查是否已关注
        var existing = followRepository.findByFollowerIdAndFollowingTypeAndFollowingId(
                followerId, followingType, followingId);

        if (existing.isPresent()) {
            // 已关注，取消关注
            followRepository.delete(existing.get());
            return false;
        } else {
            // 未关注，添加关注
            User follower = userRepository.findById(followerId)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

            Follow follow = new Follow();
            follow.setFollower(follower);
            follow.setFollowingType(followingType);
            follow.setFollowingId(followingId);
            followRepository.save(follow);
            return true;
        }
    }

    // 检查是否已关注
    public boolean isFollowing(Long followerId, String followingType, Long followingId) {
        return followRepository.findByFollowerIdAndFollowingTypeAndFollowingId(
                followerId, followingType, followingId).isPresent();
    }

    // 获取我关注的作者列表
    public Page<User> getFollowedUsers(Long followerId, Pageable pageable) {
        Page<Long> userIds = followRepository.findFollowedUserIds(followerId, pageable);
        List<User> users = userRepository.findAllById(userIds.getContent());
        return new PageImpl<>(users, pageable, userIds.getTotalElements());
    }

    // 获取我关注的文章列表
    public Page<Post> getFollowedPosts(Long followerId, Pageable pageable) {
        Page<Long> postIds = followRepository.findFollowedPostIds(followerId, pageable);
        List<Post> posts = postRepository.findAllById(postIds.getContent());
        // 按关注时间排序（这里简化处理，实际应该按follow的createdAt排序）
        return new PageImpl<>(posts, pageable, postIds.getTotalElements());
    }

    // 获取关注数量
    public long getFollowCount(Long followerId, String followingType) {
        return followRepository.countByFollowerIdAndFollowingType(followerId, followingType);
    }
}

