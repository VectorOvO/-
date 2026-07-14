package com.smartstudy.auth.controller;

import com.smartstudy.auth.dto.*;
import com.smartstudy.auth.service.AuthService;
import com.smartstudy.auth.vo.LoginVo;
import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.user.vo.UserVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;

    @PostMapping("/register")
    public ApiResponse<UserVo> register(@Valid @RequestBody RegisterRequest r) {
        return ApiResponse.ok(service.register(r));
    }

    @PostMapping("/login")
    public ApiResponse<LoginVo> login(@Valid @RequestBody LoginRequest r) {
        return ApiResponse.ok(service.login(r));
    }

    @GetMapping("/me")
    public ApiResponse<UserVo> me() {
        return ApiResponse.ok(service.me());
    }

    @PutMapping("/profile")
    public ApiResponse<UserVo> profile(@Valid @RequestBody ProfileUpdateRequest r) {
        return ApiResponse.ok(service.updateProfile(r));
    }

    @PutMapping("/password")
    public ApiResponse<Void> password(@Valid @RequestBody PasswordUpdateRequest r) {
        service.updatePassword(r);
        return ApiResponse.ok();
    }
}
