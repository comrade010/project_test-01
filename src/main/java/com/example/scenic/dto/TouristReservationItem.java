package com.example.scenic.dto;

import com.example.scenic.entity.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TouristReservationItem {

    private Long id;
    private LocalDate visitDate;
    private String slotName;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer ticketCount;
    private ReservationStatus status;
    private String reviewRemark;
    private LocalDateTime createdAt;
}
