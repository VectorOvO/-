package com.smartstudy.subject.dto;

import jakarta.validation.constraints.*;

public record SubjectRequest(@NotBlank @Size(max = 80) String name, @Size(max = 50) String category,
        @Min(1) @Max(5) Integer targetLevel, @Min(1) @Max(5) Integer currentLevel,
        @Min(1) @Max(5) Integer weaknessLevel, @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String colorTag,
        @Min(0) Integer sortOrder) {
}
