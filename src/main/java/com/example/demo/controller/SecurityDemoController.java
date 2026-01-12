package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder; // 新增
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
public class SecurityDemoController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder; // ✅ 注入加密器

    // --- 首頁 ---
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // ❌【漏洞搜尋】
    @PostMapping("/search/unsafe")
    public String searchUnsafe(@RequestParam String query, Model model) {
        String sql = "SELECT * FROM users WHERE username = '" + query + "'";
        try {
            List<Map<String, Object>> users = jdbcTemplate.queryForList(sql);
            model.addAttribute("users", users);
            model.addAttribute("msg", "❌ 不安全搜尋結果 (執行 SQL: " + sql + ")");
            model.addAttribute("isUnsafe", true);
        } catch (Exception e) {
            model.addAttribute("error", "SQL 錯誤: " + e.getMessage());
        }
        return "index";
    }

    // ✅【安全搜尋】
    @PostMapping("/search/safe")
    public String searchSafe(@RequestParam String query, Model model) {
        List<User> users = userRepository.findByUsernameSafe(query);
        model.addAttribute("users", users);
        model.addAttribute("msg", "✅ 安全搜尋結果 (參數已消毒)");
        model.addAttribute("isUnsafe", false);
        return "index";
    }

    // --- 登入功能 ---

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ❌【漏洞登入】
    @PostMapping("/login/unsafe")
    public String loginUnsafe(@RequestParam String username, @RequestParam String password, Model model) {
        String sql = "SELECT * FROM users WHERE username = '" + username + "' AND password = '" + password + "'";
        try {
            List<Map<String, Object>> users = jdbcTemplate.queryForList(sql);
            if (!users.isEmpty()) {
                model.addAttribute("msg", "🎉 恭喜！不安全登入成功！(身分: " + users.get(0).get("USERNAME") + ")");
                model.addAttribute("isSuccess", true);
            } else {
                model.addAttribute("msg", "⛔ 登入失敗 (帳號或密碼錯誤)");
                model.addAttribute("isSuccess", false);
            }
        } catch (Exception e) {
            model.addAttribute("error", "SQL 錯誤: " + e.getMessage());
        }
        return "login";
    }

    // ✅【安全登入】(已升級：支援雜湊比對)
    @PostMapping("/login/safe")
    public String loginSafe(@RequestParam String username, @RequestParam String password, Model model) {
        // 1. 先找帳號
        List<User> users = userRepository.findByUsernameSafe(username);
        
        if (!users.isEmpty()) {
            User user = users.get(0);
            // 2. ✅ 使用 matches() 來比對 (明文 vs 雜湊)
            if (passwordEncoder.matches(password, user.getPassword())) {
                model.addAttribute("msg", "✅ 安全登入成功！歡迎 " + user.getUsername());
                model.addAttribute("isSuccess", true);
                return "login";
            }
        }
        model.addAttribute("msg", "⛔ 安全登入失敗：帳號或密碼錯誤");
        model.addAttribute("isSuccess", false);
        return "login";
    }
    // --- 這裡開始是 XSS 留言板功能 ---

    @Autowired
    private com.example.demo.repository.MessageRepository messageRepository;

    // 1. 顯示留言板頁面
    @GetMapping("/xss")
    public String xssPage(Model model) {
        model.addAttribute("messages", messageRepository.findAll());
        return "xss";
    }

    // ❌【漏洞留言】直接儲存，完全不檢查
    @PostMapping("/xss/unsafe")
    public String addMessageUnsafe(@RequestParam String content) {
        com.example.demo.entity.Message msg = new com.example.demo.entity.Message();
        msg.setContent(content);
        messageRepository.save(msg);
        return "redirect:/xss";
    }

    // ✅【安全留言】雖然儲存一樣，但我們會依賴前端 Thymeleaf 做轉義 (Escaping)
    // 這裡我們也可以順便示範「後端輸入長度驗證」
    @PostMapping("/xss/safe")
    public String addMessageSafe(@RequestParam String content) {
        // 後端驗證：限制長度
        if (content.length() > 50) {
            return "redirect:/xss?error=ContentTooLong"; // 簡單處理
        }
        
        com.example.demo.entity.Message msg = new com.example.demo.entity.Message();
        msg.setContent(content);
        messageRepository.save(msg);
        return "redirect:/xss";
    }
}