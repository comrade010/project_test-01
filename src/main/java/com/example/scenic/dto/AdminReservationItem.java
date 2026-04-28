package com.example.scenic.dto;

import com.example.scenic.entity.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminReservationItem {

    private Long id;
    private String touristName;
    private String touristPhone;
    private LocalDate visitDate;
    private String slotName;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer ticketCount;
    private List<AdminReservationVisitorItem> visitors;
    private ReservationStatus status;
    private String reviewRemark;
    private LocalDateTime createdAt;
}
