package com.prepai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminGlobalStatsDto {
    private long totalUsers;
    private long activeUsersLast7Days;
    private long totalAiRoadmapsGenerated;
}
