package com.smartstudy.recommendation.strategy;

import com.smartstudy.systemconfig.service.RecommendationRuleConfigProvider;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeadlinePressureRecommendationStrategy implements RecommendationStrategy {
    private final RecommendationRuleConfigProvider config;

    private boolean hit(RecommendationContext.GoalMetric goal) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), goal.targetDate());
        return days >= 0 && days <= config.deadlineDays() && goal.progress() < Math.max(50, 100 - days * 1.5);
    }

    @Override
    public String getCode() {
        return "DEADLINE_PRESSURE";
    }

    @Override
    public boolean supports(RecommendationContext context) {
        return context.goals().stream().anyMatch(this::hit);
    }

    @Override
    public List<RecommendationCandidate> generate(RecommendationContext context) {
        return context.goals().stream().filter(this::hit)
                .map(goal -> new RecommendationCandidate(goal.id(), getCode(), "SPRINT", "目标进入冲刺期：" + goal.title(),
                        "减少非核心任务，按高频考点和错题安排每日冲刺清单。", "目标日期临近且当前进度为" + Math.round(goal.progress()) + "%。", "URGENT"))
                .toList();
    }
}
