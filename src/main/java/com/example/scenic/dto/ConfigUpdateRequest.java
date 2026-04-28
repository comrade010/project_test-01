package com.example.scenic.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConfigUpdateRequest {

    @NotNull(message = "每日最大接待量不能为空")
    @Min(value = 1, message = "每日最大接待量必须大于0")
    private Integer dailyMaxVisitors;
}
