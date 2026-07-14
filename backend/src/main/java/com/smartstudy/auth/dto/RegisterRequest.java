package com.smartstudy.auth.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]{3,19}$", message = "须以字母开头，长度4-20，仅含字母数字下划线") String username,
        @NotBlank @Size(min = 8, max = 64) String password, @NotBlank String confirmPassword,
        @NotBlank @Size(max = 60) String nickname, @NotBlank @Email String email) {
}
