package com.smartstudy.goal.controller;

import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.goal.dto.GoalRequest;
import com.smartstudy.goal.service.GoalService;
import com.smartstudy.goal.vo.GoalVo;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {
    private final GoalService service;

    @GetMapping
    public ApiResponse<List<GoalVo>> list() {
        return ApiResponse.ok(service.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<GoalVo> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @PostMapping
    public ApiResponse<GoalVo> create(@Valid @RequestBody GoalRequest r) {
        return ApiResponse.ok(service.create(r));
    }

    @PutMapping("/{id}")
    public ApiResponse<GoalVo> update(@PathVariable Long id, @Valid @RequestBody GoalRequest r) {
        return ApiResponse.ok(service.update(id, r));
    }

    @PostMapping("/{id}/{action:activate|resume|pause|complete|cancel}")
    public ApiResponse<GoalVo> transition(@PathVariable Long id, @PathVariable String action) {
        return ApiResponse.ok(service.transition(id, action));
    }
}
