package com.smartstudy.task.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TaskCompleteRequest(@Min(1) @Max(720) int actualMinutes, @Min(1) @Max(5) int completionQuality,
        @DecimalMin("0") @DecimalMax("100") BigDecimal accuracyRate, @Min(1) @Max(5) Integer difficultyScore,
        @Size(max = 1000) String note) {
}
