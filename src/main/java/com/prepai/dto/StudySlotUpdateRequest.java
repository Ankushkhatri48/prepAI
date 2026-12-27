package com.prepai.dto;

import com.prepai.entity.TaskStatus;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class StudySlotUpdateRequest {
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private Long topicId;
    private TaskStatus status;
}
