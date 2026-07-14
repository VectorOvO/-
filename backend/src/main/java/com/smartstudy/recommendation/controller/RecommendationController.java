package com.smartstudy.recommendation.controller;

import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.recommendation.service.RecommendationService;
import com.smartstudy.recommendation.vo.RecommendationVo;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService service;

    @PostMapping("/generate")
    public ApiResponse<Map<String, Integer>> generate() {
        return ApiResponse.ok(Map.of("generatedCount", service.generate()));
    }

    @GetMapping
    public ApiResponse<List<RecommendationVo>> list() {
        return ApiResponse.ok(service.list());
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unread() {
        return ApiResponse.ok(Map.of("count", service.unread()));
    }

    @PostMapping("/{id}/{action:read|accept|ignore}")
    public ApiResponse<RecommendationVo> action(@PathVariable Long id, @PathVariable String action) {
        return ApiResponse.ok(service.action(id, action));
    }
}
