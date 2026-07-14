package com.smartstudy.plan.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.Data;

@Data
@TableName("plan_stage")
public class PlanStage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;
    private String name;
    private String description;
    private Integer stageOrder;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal targetPercentage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
