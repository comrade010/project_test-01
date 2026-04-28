package com.example.scenic.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CapacityDto {

    private LocalDate visitDate;
    private Integer dailyMaxVisitors;
    private Integer dailyUsedVisitors;
    private Integer dailyRemainingVisitors;
    private List<SlotCapacityItem> slotCapacities;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SlotCapacityItem {
        private Long slotId;
        private String slotName;
        private LocalTime startTime;
        private LocalTime endTime;
        private Integer slotMaxVisitors;
        private Integer slotUsedVisitors;
        private Integer slotRemainingVisitors;
    }
}
