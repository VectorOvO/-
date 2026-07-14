package com.smartstudy.goal.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;

@Data
@TableName("goal_subject")
public class GoalSubject {
    private Long goalId;
    private Long subjectId;
    private BigDecimal weight;
}
