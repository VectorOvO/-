package com.smartstudy.record.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.Data;

@Data
@TableName("study_record")
public class StudyRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long taskId;
    private Long subjectId;
    private LocalDate studyDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer durationMinutes;
    private BigDecimal accuracyRate;
    private Integer concentrationScore;
    private Integer difficultyScore;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
