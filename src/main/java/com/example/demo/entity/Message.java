package com.example.demo.entity;

import jakarta.persistence.*; // 如果報錯改用 javax.persistence.*
import lombok.Data;

@Entity
public @Data class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content; // 留言內容
}