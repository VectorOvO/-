package com.smartstudy.recommendation.strategy;

import com.smartstudy.systemconfig.service.RecommendationRuleConfigProvider;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccuracyRecommendationStrategy implements RecommendationStrategy {
    private final RecommendationRuleConfigProvider config;

    private boolean hit(RecommendationContext.SubjectMetric x) {
        return x.accuracy() > 0 && x.accuracy() < config.accuracy();
    }

    public String getCode() {
        return "ACCURACY";
    }

    public boolean supports(RecommendationContext c) {
        return c.subjects().stream().anyMatch(this::hit);
    }

    public List<RecommendationCandidate> generate(RecommendationContext c) {
        return c.subjects().stream().filter(this::hit)
                .map(x -> new RecommendationCandidate(null, getCode(), "FOUNDATION_REVIEW", x.name() + "应优先补基础",
                        "增加概念复习和基础题，不建议立即大量学习新知识。", "近期正确率约为" + Math.round(x.accuracy() * 100) + "%。", "HIGH"))
                .toList();
    }
}
