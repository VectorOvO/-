package com.smartstudy.task.vo;

import com.smartstudy.task.entity.StudyTask;
import java.math.BigDecimal;
import java.time.*;

public record TaskVo(Long id, Long goalId, Long planId, Long stageId, Long subjectId, String title, String description,
        String taskType, String priority, String status, LocalDate plannedDate, LocalDateTime deadline,
        Integer estimatedMinutes, Integer actualMinutes, Integer completionQuality, BigDecimal accuracyRate,
        Integer difficultyScore, String completionNote, LocalDateTime completedAt) {
    public static TaskVo from(StudyTask t) {
        return new TaskVo(t.getId(), t.getGoalId(), t.getPlanId(), t.getStageId(), t.getSubjectId(), t.getTitle(),
                t.getDescription(), t.getTaskType(), t.getPriority(), t.getStatus(), t.getPlannedDate(),
                t.getDeadline(), t.getEstimatedMinutes(), t.getActualMinutes(), t.getCompletionQuality(),
                t.getAccuracyRate(), t.getDifficultyScore(), t.getCompletionNote(), t.getCompletedAt());
    }
}
