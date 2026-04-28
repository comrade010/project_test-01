package com.example.scenic.service;

import com.example.scenic.dto.LoginRequest;
import com.example.scenic.dto.RegisterRequest;
import com.example.scenic.entity.User;
import com.example.scenic.entity.enums.UserRole;
import com.example.scenic.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static com.example.scenic.common.SessionConstants.USER_ID;
import static com.example.scenic.common.SessionConstants.USER_ROLE;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public void register(RegisterRequest request) {
        userRepository.findByUsername(request.getUsername()).ifPresent(u -> {
            throw new IllegalArgumentException("用户名已存在");
        });
        userRepository.findByPhone(request.getPhone()).ifPresent(u -> {
            throw new IllegalArgumentException("手机号已注册");
        });
        userRepository.findByIdentityCard(request.getIdentityCard().toUpperCase()).ifPresent(u -> {
            throw new IllegalArgumentException("身份证号已注册");
        });

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setIdentityCard(request.getIdentityCard().toUpperCase());
        user.setRole(UserRole.TOURIST);
        userRepository.save(user);
    }

    public Map<String, Object> login(LoginRequest request, HttpSession session) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }

        session.setAttribute(USER_ID, user.getId());
        session.setAttribute(USER_ROLE, user.getRole().name());

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole().name());
        return result;
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }
}
