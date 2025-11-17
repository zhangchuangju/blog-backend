package com.example.blog.auth;

import com.example.blog.auth.dto.LoginRequest;
import com.example.blog.auth.dto.LoginResponse;
import com.example.blog.auth.dto.RegisterRequest;
import com.example.blog.auth.dto.UserInfo;
import com.example.blog.security.JwtTokenProvider;
import com.example.blog.user.model.User;
import com.example.blog.user.model.enums.UserRole;
import com.example.blog.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Assert.notNull(request, "登录请求不能为空");
        
        System.out.println("登录请求 - 用户名: " + request.username());
        
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> {
                    System.out.println("用户不存在: " + request.username());
                    return new IllegalArgumentException("用户名或密码错误");
                });

        System.out.println("找到用户: " + user.getUsername() + ", 状态: " + user.getStatus());

        if (!user.isEnabled()) {
            System.out.println("账号已被禁用: " + request.username());
            throw new IllegalStateException("账号已被禁用");
        }

        boolean passwordMatches = passwordEncoder.matches(request.password(), user.getPassword());
        System.out.println("密码匹配结果: " + passwordMatches);
        
        if (!passwordMatches) {
            System.out.println("密码不匹配 - 用户名: " + request.username());
            throw new IllegalArgumentException("用户名或密码错误");
        }

        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user);
        UserInfo userInfo = new UserInfo(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().name(),
                user.getEmail(),
                user.getAvatar());

        return new LoginResponse(token, "Bearer", jwtTokenProvider.getExpirationInMs() / 1000, userInfo);
    }

    @Transactional
    public UserInfo register(RegisterRequest request) {
        Assert.notNull(request, "注册请求不能为空");
        
        // 检查用户名是否已存在
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (request.email() != null && !request.email().isBlank()) {
            if (userRepository.findByEmail(request.email()).isPresent()) {
                throw new IllegalArgumentException("邮箱已被注册");
            }
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(request.nickname());
        user.setEmail(request.email());
        user.setRole(UserRole.READER); // 新用户默认为读者
        user.setStatus(1); // 启用状态
        
        user = userRepository.save(user);
        
        return new UserInfo(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().name(),
                user.getEmail(),
                user.getAvatar());
    }
}




