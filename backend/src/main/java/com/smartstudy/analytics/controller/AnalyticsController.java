package com.smartstudy.analytics.controller;

import com.smartstudy.analytics.service.AnalyticsService;
import com.smartstudy.common.api.ApiResponse;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService service;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(service.dashboard());
    }

    @GetMapping("/study-trend")
    public ApiResponse<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "7") int days) {
        return ApiResponse.ok(service.trend(days));
    }

    @GetMapping("/subject-distribution")
    public ApiResponse<List<Map<String, Object>>> subjects() {
        return ApiResponse.ok(service.subjects());
    }

    @GetMapping("/task-statistics")
    public ApiResponse<Map<String, Object>> tasks() {
        return ApiResponse.ok(service.tasks());
    }

    @GetMapping("/goal-progress")
    public ApiResponse<List<Map<String, Object>>> goals() {
        return ApiResponse.ok(service.goals());
    }

    @GetMapping("/subject-ranking")
    public ApiResponse<List<Map<String, Object>>> ranking() {
        return ApiResponse.ok(service.ranking());
    }
}
