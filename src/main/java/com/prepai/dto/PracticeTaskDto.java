package com.prepai.dto;

import com.prepai.entity.Difficulty;
import com.prepai.entity.Platform;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PracticeTaskDto {
    private Long id;
    private Long topicId;
    private String title;
    private Platform platform;
    private Difficulty difficulty;
    private String url;
    private boolean isCompleted;
    private boolean unlocked;
}
