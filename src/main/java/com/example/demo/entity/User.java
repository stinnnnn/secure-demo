package com.example.demo.entity;

import jakarta.persistence.*; // 如果報錯，改用 javax.persistence.*
import lombok.Data;

@Entity
@Data
@Table(name = "users") // 對應資料庫的 users 表格
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String role; // ADMIN 或 USER
}