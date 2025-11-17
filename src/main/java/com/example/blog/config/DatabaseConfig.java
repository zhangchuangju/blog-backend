package com.example.blog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.net.URI;

/**
 * 数据库配置
 * 用于处理 Railway 等平台提供的 mysql:// 格式的连接字符串
 * Railway 提供 MYSQL_URL 格式：mysql://user:password@host:port/database
 */
@Configuration
@Profile("prod")
public class DatabaseConfig {

    @Value("${MYSQL_URL:}")
    private String mysqlUrl;

    @Bean
    @Primary
    public DataSource dataSource(
            @Value("${spring.datasource.url:}") String jdbcUrl,
            @Value("${spring.datasource.username:}") String username,
            @Value("${spring.datasource.password:}") String password) {
        
        // 如果提供了 MYSQL_URL（Railway 格式），优先使用
        if (mysqlUrl != null && !mysqlUrl.isEmpty() && mysqlUrl.startsWith("mysql://")) {
            return parseMysqlUrl(mysqlUrl);
        }
        
        // 否则使用配置文件中的 JDBC URL（如果已配置）
        if (jdbcUrl != null && !jdbcUrl.isEmpty() && jdbcUrl.startsWith("jdbc:")) {
            DataSourceBuilder<?> builder = DataSourceBuilder.create();
            builder.url(jdbcUrl);
            if (username != null && !username.isEmpty()) {
                builder.username(username);
            }
            if (password != null && !password.isEmpty()) {
                builder.password(password);
            }
            return builder.build();
        }
        
        // 如果都没有，返回 null，让 Spring Boot 使用默认配置
        return null;
    }

    private DataSource parseMysqlUrl(String url) {
        try {
            // 解析 mysql://user:password@host:port/database
            // 将 mysql:// 替换为 http:// 以便 URI 解析
            URI uri = new URI(url.replace("mysql://", "http://"));
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 3306;
            String database = uri.getPath().substring(1); // 去掉开头的 /
            String userInfo = uri.getUserInfo();
            String[] userPass = userInfo != null ? userInfo.split(":") : new String[]{"", ""};
            String username = userPass.length > 0 ? userPass[0] : "";
            String password = userPass.length > 1 ? userPass[1] : "";

            String jdbcUrl = String.format(
                    "jdbc:mysql://%s:%d/%s?useSSL=true&serverTimezone=UTC&characterEncoding=UTF-8",
                    host, port, database
            );

            return DataSourceBuilder.create()
                    .url(jdbcUrl)
                    .username(username)
                    .password(password)
                    .driverClassName("com.mysql.cj.jdbc.Driver")
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse MYSQL_URL: " + url, e);
        }
    }
}

