package com.smartstudy.auth.dto;

import jakarta.validation.constraints.*;

public record ProfileUpdateRequest(@NotBlank @Size(max = 60) String nickname, @NotBlank @Email String email,
        @Size(max = 40) String studyStage, @Min(10) @Max(1440) Integer dailyAvailableMinutes,
        @Size(max = 255) String avatarUrl) {
}
