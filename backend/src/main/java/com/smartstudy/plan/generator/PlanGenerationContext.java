package com.smartstudy.plan.generator;

import com.smartstudy.goal.entity.LearningGoal;
import com.smartstudy.subject.entity.Subject;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public record PlanGenerationContext(LearningGoal goal, LocalDate startDate, LocalDate targetDate, int dailyMinutes,
        List<WeightedSubject> subjects) {
    public record WeightedSubject(Subject subject, BigDecimal weight) {
    }
}
