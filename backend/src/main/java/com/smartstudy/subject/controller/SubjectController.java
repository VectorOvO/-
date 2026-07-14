package com.smartstudy.subject.controller;

import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.subject.dto.SubjectRequest;
import com.smartstudy.subject.service.SubjectService;
import com.smartstudy.subject.vo.SubjectVo;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {
    private final SubjectService service;

    @GetMapping
    public ApiResponse<List<SubjectVo>> list() {
        return ApiResponse.ok(service.list());
    }

    @PostMapping
    public ApiResponse<SubjectVo> create(@Valid @RequestBody SubjectRequest r) {
        return ApiResponse.ok(service.create(r));
    }

    @PutMapping("/{id}")
    public ApiResponse<SubjectVo> update(@PathVariable Long id, @Valid @RequestBody SubjectRequest r) {
        return ApiResponse.ok(service.update(id, r));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok();
    }
}
