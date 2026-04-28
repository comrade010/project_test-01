package com.example.scenic.controller;

import com.example.scenic.common.ApiResponse;
import com.example.scenic.dto.ConfigUpdateRequest;
import com.example.scenic.dto.ReservationReviewRequest;
import com.example.scenic.dto.TimeSlotRequest;
import com.example.scenic.entity.enums.UserRole;
import com.example.scenic.service.ConfigService;
import com.example.scenic.service.ReservationService;
import com.example.scenic.service.SessionService;
import com.example.scenic.service.TimeSlotService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final SessionService sessionService;
    private final TimeSlotService timeSlotService;
    private final ConfigService configService;
    private final ReservationService reservationService;

    @GetMapping("/timeslots")
    public ApiResponse<Object> listSlots(HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok(timeSlotService.listAll());
    }

    @PostMapping("/timeslots")
    public ApiResponse<Object> createSlot(@RequestBody @Valid TimeSlotRequest request, HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok("新增成功", timeSlotService.create(request));
    }

    @PutMapping("/timeslots/{id}")
    public ApiResponse<Object> updateSlot(@PathVariable Long id,
                                          @RequestBody @Valid TimeSlotRequest request,
                                          HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok("更新成功", timeSlotService.update(id, request));
    }

    @DeleteMapping("/timeslots/{id}")
    public ApiResponse<Object> deleteSlot(@PathVariable Long id, HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        timeSlotService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/flow-config")
    public ApiResponse<Object> getFlowConfig(HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok(configService.getFlowConfig());
    }

    @PutMapping("/flow-config")
    public ApiResponse<Object> updateFlowConfig(@RequestBody @Valid ConfigUpdateRequest request,
                                                HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        configService.setDailyMaxVisitors(request.getDailyMaxVisitors());
        return ApiResponse.ok("更新成功", null);
    }

    @PostMapping("/reservations/{id}/review")
    public ApiResponse<Object> review(@PathVariable Long id,
                                      @RequestBody @Valid ReservationReviewRequest request,
                                      HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        reservationService.review(id, request);
        return ApiResponse.ok("审核完成", null);
    }

    @GetMapping("/statistics")
    public ApiResponse<Object> statistics(HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok(reservationService.statistics());
    }

    @GetMapping("/statistics/daily-period")
    public ApiResponse<Object> dailyPeriodStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        sessionService.requireRole(session, UserRole.ADMIN);
        return ApiResponse.ok(reservationService.dailyPeriodStatistics(startDate, endDate));
    }
}