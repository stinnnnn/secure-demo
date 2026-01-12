package com.example.demo;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder; // 記得引入這個

@Configuration
public class DataInit {

    // 這裡多注入了一個 PasswordEncoder 用來加密
    @Bean
    public CommandLineRunner init(UserRepository repo, PasswordEncoder passwordEncoder) {
        return args -> {
            // 建立管理員 (駭客的目標)
            User admin = new User();
            admin.setUsername("admin");
            // ✅ 重點：這裡用 encode() 把密碼變成亂碼
            admin.setPassword(passwordEncoder.encode("admin123")); 
            admin.setRole("ADMIN");
            repo.save(admin);

            // 建立一般用戶
            User user = new User();
            user.setUsername("student");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setRole("USER");
            repo.save(user);
            
            System.out.println("✅ 測試資料已建立 (密碼已加密)");
        };
    }
}