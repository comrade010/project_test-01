package com.example.scenic.controller;

import com.example.scenic.common.ApiResponse;
import com.example.scenic.service.ReservationService;
import com.example.scenic.service.TimeSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final TimeSlotService timeSlotService;
    private final ReservationService reservationService;

    @GetMapping("/timeslots")
    public ApiResponse<Object> enabledSlots() {
        return ApiResponse.ok(timeSlotService.listEnabled());
    }

    @GetMapping("/capacity")
    public ApiResponse<Object> capacity(
            @RequestParam("visitDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate) {
        return ApiResponse.ok(reservationService.capacityByDate(visitDate, timeSlotService.listEnabled()));
    }
}
