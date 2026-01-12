package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // 1. 定義加密器工具 (BCrypt)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. 設定網頁權限 (Demo 專用設定)
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll() // 允許所有人訪問所有頁面 (不做權限擋牆)
            )
            .csrf(csrf -> csrf.disable()) // 關閉 CSRF 防護 (為了方便測試 POST 攻擊)
            .headers(headers -> headers.frameOptions(frame -> frame.disable())); // 讓 H2 Console 能正常顯示
        
        return http.build();
    }
}