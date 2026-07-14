package com.smartstudy.goal.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record GoalRequest(@NotBlank @Size(max = 120) String title, @Size(max = 1000) String description,
        @NotBlank @Pattern(regexp = "POSTGRADUATE_EXAM|CET|COURSE_EXAM|GENERAL") String goalType,
        @NotNull @Future LocalDate targetDate, @Min(10) @Max(1440) int dailyMinutes,
        @NotEmpty List<SubjectWeight> subjects) {
    public record SubjectWeight(@NotNull Long subjectId,
            @NotNull @DecimalMin("0.1") @DecimalMax("10") BigDecimal weight) {
    }
}
