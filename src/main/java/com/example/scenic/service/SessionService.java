package com.example.scenic.service;

import com.example.scenic.entity.User;
import com.example.scenic.entity.enums.UserRole;
import com.example.scenic.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static com.example.scenic.common.SessionConstants.USER_ID;
import static com.example.scenic.common.SessionConstants.USER_ROLE;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final UserRepository userRepository;

    public User requireLogin(HttpSession session) {
        Object userIdObj = session.getAttribute(USER_ID);
        if (userIdObj == null) {
            throw new IllegalStateException("请先登录");
        }
        Long userId = (Long) userIdObj;
        return userRepository.findById(userId).orElseThrow(() -> new IllegalStateException("用户不存在"));
    }

    public User requireRole(HttpSession session, UserRole role) {
        User user = requireLogin(session);
        Object roleObj = session.getAttribute(USER_ROLE);
        if (roleObj == null || !role.name().equals(roleObj.toString())) {
            throw new IllegalStateException("无权限访问");
        }
        if (user.getRole() != role) {
            throw new IllegalStateException("无权限访问");
        }
        return user;
    }
}
