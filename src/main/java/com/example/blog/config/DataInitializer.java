package com.example.blog.config;

import com.example.blog.user.model.User;
import com.example.blog.user.model.enums.UserRole;
import com.example.blog.user.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        // 如果数据库中还没有管理员用户，创建一个
        var existingAdmin = userRepository.findByUsername("admin");
        if (existingAdmin.isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            String encodedPassword = passwordEncoder.encode("admin123");
            admin.setPassword(encodedPassword);
            admin.setNickname("管理员");
            admin.setEmail("admin@example.com");
            admin.setRole(UserRole.ADMIN);
            admin.setStatus(1);
            userRepository.save(admin);
            System.out.println("========================================");
            System.out.println("管理员用户已创建: admin / admin123");
            System.out.println("密码哈希: " + encodedPassword);
            System.out.println("========================================");
        } else {
            User admin = existingAdmin.get();
            System.out.println("========================================");
            System.out.println("管理员用户已存在: " + admin.getUsername());
            System.out.println("用户状态: " + admin.getStatus());
            System.out.println("========================================");
            
            // 如果密码不是 BCrypt 格式，重新设置密码
            String currentPassword = admin.getPassword();
            if (currentPassword == null || !currentPassword.startsWith("$2a$")) {
                System.out.println("检测到密码格式不正确，正在更新...");
                admin.setPassword(passwordEncoder.encode("admin123"));
                userRepository.save(admin);
                System.out.println("密码已更新为: admin123");
            }
        }
    }
}

