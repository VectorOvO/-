package com.smartstudy.plan.vo;

import com.smartstudy.plan.entity.*;
import java.time.LocalDate;
import java.util.List;

public record PlanVo(Long id, Long goalId, String name, String planType, LocalDate startDate, LocalDate endDate,
        Integer totalDays, Integer dailyMinutes, String status, List<StageVo> stages, long taskCount) {
    public record StageVo(Long id, String name, String description, Integer stageOrder, LocalDate startDate,
            LocalDate endDate) {
        public static StageVo from(PlanStage s) {
            return new StageVo(s.getId(), s.getName(), s.getDescription(), s.getStageOrder(), s.getStartDate(),
                    s.getEndDate());
        }
    }
}
