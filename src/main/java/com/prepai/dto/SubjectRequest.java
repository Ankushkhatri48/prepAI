package com.prepai.dto;

import com.prepai.entity.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubjectRequest {
    @NotBlank
    private String name;

    @NotNull
    private Priority priority;

    private Integer weightPercent;
}
