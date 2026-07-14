package com.smartstudy.task.dto;

import jakarta.validation.constraints.*;
import java.time.*;

public record TaskRequest(Long goalId, Long planId, Long stageId, Long subjectId,
        @NotBlank @Size(max = 160) String title, @Size(max = 1000) String description,
        @NotBlank @Pattern(regexp = "DAILY|REVIEW|EXAM|MILESTONE") String taskType,
        @Pattern(regexp = "LOW|MEDIUM|HIGH|URGENT") String priority, @NotNull LocalDate plannedDate,
        LocalDateTime deadline, @Min(1) @Max(720) int estimatedMinutes) {
}
