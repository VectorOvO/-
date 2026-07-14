package com.smartstudy.recommendation.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("recommendation")
public class Recommendation {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long goalId;
    private String strategyCode;
    private String recommendationType;
    private String title;
    private String content;
    private String reason;
    private String priority;
    private String status;
    private LocalDateTime generatedAt;
    private LocalDateTime readAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime expiresAt;
}
