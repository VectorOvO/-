package com.smartstudy.plan.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.*;
import lombok.Data;

@Data
@TableName("learning_plan")
public class LearningPlan {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long goalId;
    private String name;
    private String planType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalDays;
    private Integer dailyMinutes;
    private String status;
    private String generationSource;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
