package com.prepai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserStatsDto {
    private Long id;
    private String name;
    private String email;
    private String role;
    private boolean enabled;
    private double dailyHours;
    private LocalDateTime lastActiveAt;
    private Map<String, Double> subjectCompletionPercent;
}
