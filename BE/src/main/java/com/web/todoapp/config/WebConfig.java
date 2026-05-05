package com.web.todoapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Áp dụng cho tất cả API
                .allowedOrigins("http://localhost:3000", "http://localhost:5173") // Port của React/Vite
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Các method CRUD ông đang làm
                .allowedHeaders("*") // Chấp nhận mọi Header (quan trọng để gửi Token)
                .allowCredentials(true) // Cho phép gửi Cookie/Auth header
                .maxAge(3600); // Cache cấu hình CORS trong 1 tiếng để tăng tốc
    }
}