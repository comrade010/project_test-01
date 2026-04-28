package com.example.scenic.controller;

import com.example.scenic.common.ApiResponse;
import com.example.scenic.dto.LoginRequest;
import com.example.scenic.dto.RegisterRequest;
import com.example.scenic.entity.User;
import com.example.scenic.entity.enums.UserRole;
import com.example.scenic.repository.UserRepository;
import com.example.scenic.service.AuthService;
import com.example.scenic.service.SessionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SessionService sessionService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    public ApiResponse<Object> register(@RequestBody @Valid RegisterRequest request) {
        authService.register(request);
        return ApiResponse.ok("注册成功", null);
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody @Valid LoginRequest request, HttpSession session) {
        return ApiResponse.ok("登录成功", authService.login(request, session));
    }

    @PostMapping("/logout")
    public ApiResponse<Object> logout(HttpSession session) {
        authService.logout(session);
        return ApiResponse.ok("已退出登录", null);
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(HttpSession session) {
        User user = sessionService.requireLogin(session);
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("phone", user.getPhone());
        result.put("identityCard", user.getIdentityCard());
        result.put("role", user.getRole().name());
        return ApiResponse.ok(result);
    }

    @GetMapping("/tourists")
    public ApiResponse<Object> touristUsers(HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok(userRepository.findByRole(UserRole.TOURIST));
    }
}
