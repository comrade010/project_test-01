package com.example.scenic.controller;

import com.example.scenic.common.ApiResponse;
import com.example.scenic.dto.ReservationCreateRequest;
import com.example.scenic.entity.User;
import com.example.scenic.entity.enums.UserRole;
import com.example.scenic.service.ReservationService;
import com.example.scenic.service.SessionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final SessionService sessionService;

    @PostMapping
    public ApiResponse<Object> create(@RequestBody @Valid ReservationCreateRequest request, HttpSession session) {
        User user = sessionService.requireRole(session, UserRole.TOURIST);
        reservationService.create(user, request);
        return ApiResponse.ok("预约提交成功", null);
    }

    @GetMapping("/mine")
    public ApiResponse<Object> mine(HttpSession session) {
        User user = sessionService.requireRole(session, UserRole.TOURIST);
        return ApiResponse.ok(reservationService.listMineForTourist(user.getId()));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Object> cancel(@PathVariable Long id, HttpSession session) {
        User user = sessionService.requireRole(session, UserRole.TOURIST);
        reservationService.cancel(id, user.getId());
        return ApiResponse.ok("取消成功", null);
    }

    @GetMapping("/admin/all")
    public ApiResponse<Object> listAll(HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok(reservationService.listAllForAdmin());
    }
}
