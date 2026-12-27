package com.prepai.dto;

import com.prepai.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicDto {
    private Long id;
    private Long subjectId;
    private String subjectName;
    private String title;
    private String description;
    private int orderIndex;
    private int estimatedMinutes;
    private TaskStatus status;
    private List<PracticeTaskDto> practiceTasks;
}
