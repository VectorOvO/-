package com.smartstudy.task.controller;

import com.smartstudy.common.api.*;
import com.smartstudy.task.dto.*;
import com.smartstudy.task.service.TaskService;
import com.smartstudy.task.vo.TaskVo;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService service;

    @GetMapping
    public ApiResponse<PageResponse<TaskVo>> page(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long subjectId, @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {
        return ApiResponse.ok(service.page(page, size, date, subjectId, status, priority));
    }

    @GetMapping("/today")
    public ApiResponse<List<TaskVo>> today() {
        return ApiResponse.ok(service.today());
    }

    @GetMapping("/upcoming")
    public ApiResponse<List<TaskVo>> upcoming() {
        return ApiResponse.ok(service.upcoming());
    }

    @GetMapping("/overdue")
    public ApiResponse<List<TaskVo>> overdue() {
        return ApiResponse.ok(service.overdue());
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskVo> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @PostMapping
    public ApiResponse<TaskVo> create(@Valid @RequestBody TaskRequest r) {
        return ApiResponse.ok(service.create(r));
    }

    @PutMapping("/{id}")
    public ApiResponse<TaskVo> update(@PathVariable Long id, @Valid @RequestBody TaskRequest r) {
        return ApiResponse.ok(service.update(id, r));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<TaskVo> complete(@PathVariable Long id, @Valid @RequestBody TaskCompleteRequest r) {
        return ApiResponse.ok(service.complete(id, r));
    }

    @PostMapping("/{id}/{action:start|cancel|reopen}")
    public ApiResponse<TaskVo> transition(@PathVariable Long id, @PathVariable String action) {
        return ApiResponse.ok(service.transition(id, action));
    }
}
