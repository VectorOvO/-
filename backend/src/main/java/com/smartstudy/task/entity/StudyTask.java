package com.smartstudy.task.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.Data;

@Data
@TableName("study_task")
public class StudyTask {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long goalId;
    private Long planId;
    private Long stageId;
    private Long subjectId;
    private String title;
    private String description;
    private String taskType;
    private String priority;
    private String status;
    private LocalDate plannedDate;
    private LocalDateTime deadline;
    private Integer estimatedMinutes;
    private Integer actualMinutes;
    private Integer completionQuality;
    private BigDecimal accuracyRate;
    private Integer difficultyScore;
    private String completionNote;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @Version
    private Integer version;
}
