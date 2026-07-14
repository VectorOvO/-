package com.smartstudy.record.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record StudyRecordRequest(Long taskId, @NotNull Long subjectId, @NotNull LocalDate studyDate,
        LocalTime startTime, LocalTime endTime, @Min(1) @Max(720) int durationMinutes,
        @DecimalMin("0") @DecimalMax("100") BigDecimal accuracyRate, @Min(1) @Max(5) Integer concentrationScore,
        @Min(1) @Max(5) Integer difficultyScore, @Size(max = 1000) String note) {
}
