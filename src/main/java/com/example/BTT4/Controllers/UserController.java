package com.example.BTT4.Controllers;

import com.example.BTT4.Models.User;
import com.example.BTT4.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        if (userRepository.findByUsername(user.getUsername()) != null) {
            model.addAttribute("error", "Username đã tồn tại!");
            return "user/register";
        }
        // Bắt buộc: Mã hóa mật khẩu trước khi lưu xuống DB
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "redirect:/login"; // Đăng ký xong tự động chuyển sang trang đăng nhập
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "user/login"; // Trỏ tới giao diện login.html
    }
    // LƯU Ý: Không cần viết @PostMapping("/login") vì Spring Security tự lo việc bắt Request Login và xác thực.
}