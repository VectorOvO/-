package com.smartstudy.notification.controller;

import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.notification.service.NotificationService;
import com.smartstudy.notification.vo.NotificationVo;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service;

    @GetMapping
    public ApiResponse<List<NotificationVo>> list() {
        return ApiResponse.ok(service.list());
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unread() {
        return ApiResponse.ok(Map.of("count", service.unread()));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<NotificationVo> read(@PathVariable Long id) {
        return ApiResponse.ok(service.read(id));
    }

    @PostMapping("/read-all")
    public ApiResponse<Void> all() {
        service.readAll();
        return ApiResponse.ok();
    }
}
