package com.smartstudy.plan.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record PlanGenerateRequest(@NotNull Long goalId, @NotNull @Future LocalDate targetDate,
        @Min(10) @Max(1440) int dailyMinutes) {
}
