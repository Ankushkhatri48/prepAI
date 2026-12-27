package com.prepai.dto;

import com.prepai.entity.Priority;
import com.prepai.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudySlotDto {
    private Long id;
    private Long topicId;
    private String topicTitle;
    private String subjectName;
    private Priority priority;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private TaskStatus status;
}
