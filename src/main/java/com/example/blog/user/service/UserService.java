package com.example.blog.user.service;

import com.example.blog.user.dto.UpdateUserRequest;
import com.example.blog.user.model.User;
import com.example.blog.user.repository.UserRepository;
import com.example.blog.post.repository.PostLikeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PostLikeRepository postLikeRepository;

    public UserService(UserRepository userRepository, PostLikeRepository postLikeRepository) {
        this.userRepository = userRepository;
        this.postLikeRepository = postLikeRepository;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    public long getUserReceivedLikes(Long userId) {
        User user = getUserById(userId);
        return postLikeRepository.countByAuthor(user);
    }

    @Transactional
    public User updateUser(Long id, UpdateUserRequest request) {
        User user = getUserById(id);
        
        if (StringUtils.hasText(request.nickname())) {
            user.setNickname(request.nickname());
        }
        
        // 邮箱不允许修改，注册时确定后不可更改
        
        if (request.avatar() != null) {
            user.setAvatar(request.avatar());
        }
        
        if (request.bio() != null) {
            user.setBio(request.bio());
        }
        
        return userRepository.save(user);
    }
}

