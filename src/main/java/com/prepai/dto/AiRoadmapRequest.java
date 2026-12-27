package com.prepai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class AiRoadmapRequest {
    @NotBlank
    private String goal;

    private List<String> subjects;

    @Min(1)
    @Max(16)
    private double dailyHours = 4.0;

    @Min(1)
    @Max(180)
    private int totalDays = 30;
}
