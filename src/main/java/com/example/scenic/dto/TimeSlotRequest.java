package com.example.scenic.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
public class TimeSlotRequest {

    @NotBlank(message = "时段名称不能为空")
    private String slotName;

    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

    @NotNull(message = "时段最大人数不能为空")
    @Min(value = 1, message = "时段最大人数必须大于0")
    private Integer maxVisitors;

    private Boolean enabled = true;
}
