package com.prepai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import java.util.List;

@Data
public class AiRoadmapRequest {
    private String goal;

    private List<String> subjects;

    private String syllabusText;

    private String syllabusImageBase64;

    private String syllabusImageMimeType;

    private String preferredStartTime;

    @Min(1)
    @Max(16)
    private double dailyHours = 4.0;

    @Min(1)
    @Max(180)
    private int totalDays = 30;
}
