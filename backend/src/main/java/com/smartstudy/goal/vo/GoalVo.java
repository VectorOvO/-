package com.smartstudy.goal.vo;

import com.smartstudy.goal.entity.LearningGoal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record GoalVo(Long id, String title, String description, String goalType, LocalDate targetDate,
        Integer dailyMinutes, String status, BigDecimal progress, List<Long> subjectIds) {
    public static GoalVo from(LearningGoal g, List<Long> ids) {
        return new GoalVo(g.getId(), g.getTitle(), g.getDescription(), g.getGoalType(), g.getTargetDate(),
                g.getDailyMinutes(), g.getStatus(), g.getProgress(), ids);
    }
}
