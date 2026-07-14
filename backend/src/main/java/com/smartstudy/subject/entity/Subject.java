package com.smartstudy.subject.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("subject")
public class Subject {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String name;
    private String category;
    private Integer targetLevel;
    private Integer currentLevel;
    private Integer weaknessLevel;
    private String colorTag;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
