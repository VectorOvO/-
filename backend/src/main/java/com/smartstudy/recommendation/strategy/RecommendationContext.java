package com.smartstudy.recommendation.strategy;

import java.time.LocalDate;
import java.util.*;

public record RecommendationContext(Long userId, List<SubjectMetric> subjects, int overdueCount, int maxSessionMinutes,
        List<GoalMetric> goals) {
    public record SubjectMetric(Long id, String name, int weakness, double completionRate, double studyShare,
            double expectedShare, double accuracy) {
    }

    public record GoalMetric(Long id, String title, LocalDate targetDate, double progress) {
    }
}
