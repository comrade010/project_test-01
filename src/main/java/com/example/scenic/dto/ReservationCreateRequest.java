package com.example.scenic.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ReservationCreateRequest {

    @NotNull(message = "预约日期不能为空")
    private LocalDate visitDate;

    @NotNull(message = "预约时段不能为空")
    private Long slotId;

    @NotNull(message = "预约人数不能为空")
    @Min(value = 1, message = "至少预约1人")
    @Max(value = 5, message = "最多预约5人")
    private Integer ticketCount;

    @NotNull(message = "预约对象列表不能为空")
    @Size(min = 1, max = 5, message = "预约对象人数必须在1到5人之间")
    @Valid
    private List<ReservationVisitorRequest> visitors;
}
