package com.smartstudy.plan.generator;

import java.time.LocalDate;
import java.util.List;

public record PlanBlueprint(String planName, String planType, LocalDate startDate, LocalDate endDate, int totalDays,
        int dailyMinutes, List<StageSpec> stages, String summary) {
    public record StageSpec(String name, String description, int order, LocalDate startDate, LocalDate endDate,
            double targetPercentage, List<TaskSpec> tasks) {
    }

    public record TaskSpec(Long subjectId, String title, String taskType, String priority, LocalDate plannedDate,
            int minutes) {
    }
}
