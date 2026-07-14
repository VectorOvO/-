package com.smartstudy.auth.dto;

import jakarta.validation.constraints.*;

public record PasswordUpdateRequest(@NotBlank String oldPassword, @NotBlank @Size(min = 8, max = 64) String newPassword,
        @NotBlank String confirmPassword) {
}
