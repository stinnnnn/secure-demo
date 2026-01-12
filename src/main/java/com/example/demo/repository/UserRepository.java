package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    
    // ✅ 這是 Spring Data JPA 自動生成的「安全查詢」，絕對防禦 SQL Injection
    List<User> findByUsername(String username);

    // ✅ 這是手寫 SQL 的「安全版」，使用了 :username 參數綁定
    @Query("SELECT u FROM User u WHERE u.username = :username")
    List<User> findByUsernameSafe(@Param("username") String username);
}