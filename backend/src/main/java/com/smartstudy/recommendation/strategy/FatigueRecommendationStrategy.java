package com.smartstudy.recommendation.strategy;

import com.smartstudy.systemconfig.service.RecommendationRuleConfigProvider;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FatigueRecommendationStrategy implements RecommendationStrategy {
    private final RecommendationRuleConfigProvider config;

    public String getCode() {
        return "FATIGUE";
    }

    public boolean supports(RecommendationContext c) {
        return c.maxSessionMinutes() > config.fatigueMinutes();
    }

    public List<RecommendationCandidate> generate(RecommendationContext c) {
        return List.of(new RecommendationCandidate(null, getCode(), "HEALTH", "避免超长连续学习",
                "建议每60—90分钟休息10分钟，将长任务拆分为多个专注时段。", "最近出现单次" + c.maxSessionMinutes() + "分钟的学习记录。", "MEDIUM"));
    }
}
