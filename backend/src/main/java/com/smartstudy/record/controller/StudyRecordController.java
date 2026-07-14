package com.smartstudy.record.controller;

import com.smartstudy.common.api.ApiResponse;
import com.smartstudy.record.dto.StudyRecordRequest;
import com.smartstudy.record.service.StudyRecordService;
import com.smartstudy.record.vo.StudyRecordVo;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/study-records")
@RequiredArgsConstructor
public class StudyRecordController {
    private final StudyRecordService service;

    @GetMapping
    public ApiResponse<List<StudyRecordVo>> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(required = false) Long subjectId) {
        return ApiResponse.ok(service.list(start, end, subjectId));
    }

    @GetMapping("/recent/{days:7|30}")
    public ApiResponse<List<StudyRecordVo>> recent(@PathVariable int days) {
        return ApiResponse.ok(service.recent(days));
    }

    @PostMapping
    public ApiResponse<StudyRecordVo> create(@Valid @RequestBody StudyRecordRequest r) {
        return ApiResponse.ok(service.create(r));
    }

    @PutMapping("/{id}")
    public ApiResponse<StudyRecordVo> update(@PathVariable Long id, @Valid @RequestBody StudyRecordRequest r) {
        return ApiResponse.ok(service.update(id, r));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok();
    }
}
