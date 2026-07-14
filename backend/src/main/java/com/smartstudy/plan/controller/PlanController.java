package com.smartstudy.plan.controller;

import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.plan.dto.PlanGenerateRequest;
import com.smartstudy.plan.service.PlanService;
import com.smartstudy.plan.vo.PlanVo;
import com.smartstudy.task.vo.TaskVo;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {
    private final PlanService service;

    @PostMapping("/generate")
    public ApiResponse<Map<String, Object>> generate(@Valid @RequestBody PlanGenerateRequest r) {
        return ApiResponse.ok(service.generate(r));
    }

    @GetMapping
    public ApiResponse<List<PlanVo>> list() {
        return ApiResponse.ok(service.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<PlanVo> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @GetMapping("/{id}/stages")
    public ApiResponse<List<PlanVo.StageVo>> stages(@PathVariable Long id) {
        return ApiResponse.ok(service.stages(id));
    }

    @GetMapping("/{id}/tasks")
    public ApiResponse<List<TaskVo>> tasks(@PathVariable Long id) {
        return ApiResponse.ok(service.tasks(id));
    }
}
