package com.smartstudy.goal.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.Data;

@Data
@TableName("learning_goal")
public class LearningGoal {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String title;
    private String description;
    private String goalType;
    private LocalDate targetDate;
    private Integer dailyMinutes;
    private String status;
    private BigDecimal progress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @Version
    private Integer version;
}
