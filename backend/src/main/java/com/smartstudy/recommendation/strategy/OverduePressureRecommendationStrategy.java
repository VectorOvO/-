package com.smartstudy.recommendation.strategy;

import com.smartstudy.systemconfig.service.RecommendationRuleConfigProvider;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OverduePressureRecommendationStrategy implements RecommendationStrategy {
    private final RecommendationRuleConfigProvider config;

    public String getCode() {
        return "OVERDUE_PRESSURE";
    }

    public boolean supports(RecommendationContext c) {
        return c.overdueCount() >= config.overdueCount();
    }

    public List<RecommendationCandidate> generate(RecommendationContext c) {
        return List.of(new RecommendationCandidate(null, getCode(), "TASK_ADJUSTMENT", "当前延期压力较高",
                "减少每日任务量、拆分大任务，并延长非紧急任务截止时间。", "当前存在" + c.overdueCount() + "项延期任务。", "URGENT"));
    }
}
