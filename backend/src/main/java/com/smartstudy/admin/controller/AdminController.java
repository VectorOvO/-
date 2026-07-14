package com.smartstudy.admin.controller;

import com.smartstudy.admin.service.AdminService;
import com.smartstudy.admin.vo.SystemConfigVo;
import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.common.api.PageResponse;
import com.smartstudy.user.vo.UserVo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService service;

    public record ConfigUpdateRequest(@NotBlank String configValue) {
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(service.dashboard());
    }

    @GetMapping("/users")
    public ApiResponse<PageResponse<UserVo>> users(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(service.users(page, size, keyword));
    }

    @PostMapping("/users/{id}/enable")
    public ApiResponse<UserVo> enable(@PathVariable Long id) {
        return ApiResponse.ok(service.status(id, "ENABLED"));
    }

    @PostMapping("/users/{id}/disable")
    public ApiResponse<UserVo> disable(@PathVariable Long id) {
        return ApiResponse.ok(service.status(id, "DISABLED"));
    }

    @GetMapping("/configs")
    public ApiResponse<List<SystemConfigVo>> configs() {
        return ApiResponse.ok(service.configs());
    }

    @PutMapping("/configs/{id}")
    public ApiResponse<SystemConfigVo> update(@PathVariable Long id, @Valid @RequestBody ConfigUpdateRequest request) {
        return ApiResponse.ok(service.update(id, request.configValue()));
    }
}
