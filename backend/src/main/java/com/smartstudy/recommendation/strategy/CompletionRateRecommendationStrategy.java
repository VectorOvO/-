package com.smartstudy.recommendation.strategy;

import com.smartstudy.systemconfig.service.RecommendationRuleConfigProvider;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompletionRateRecommendationStrategy implements RecommendationStrategy {
    private final RecommendationRuleConfigProvider config;

    public String getCode() {
        return "COMPLETION_RATE";
    }

    public boolean supports(RecommendationContext c) {
        return c.subjects().stream().anyMatch(x -> x.completionRate() < config.completionRate());
    }

    public List<RecommendationCandidate> generate(RecommendationContext c) {
        return c.subjects().stream().filter(x -> x.completionRate() < config.completionRate())
                .map(x -> new RecommendationCandidate(null, getCode(), "TASK_ADJUSTMENT", x.name() + "任务完成率偏低",
                        "提高该学科任务优先级，适当减少低优先级任务，并把大任务拆成30—60分钟的小任务。",
                        "最近七天完成率为" + Math.round(x.completionRate() * 100) + "%，低于阈值。", "HIGH"))
                .toList();
    }
}
