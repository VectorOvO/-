package com.smartstudy.recommendation.strategy;

import com.smartstudy.systemconfig.service.RecommendationRuleConfigProvider;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StudyBalanceRecommendationStrategy implements RecommendationStrategy {
    private final RecommendationRuleConfigProvider config;

    public String getCode() {
        return "STUDY_BALANCE";
    }

    private boolean hit(RecommendationContext.SubjectMetric x) {
        return x.weakness() >= 4 && x.expectedShare() - x.studyShare() > config.balanceGap();
    }

    public boolean supports(RecommendationContext c) {
        return c.subjects().stream().anyMatch(this::hit);
    }

    public List<RecommendationCandidate> generate(RecommendationContext c) {
        return c.subjects().stream().filter(this::hit)
                .map(x -> new RecommendationCandidate(null, getCode(), "TIME_ALLOCATION", "增加" + x.name() + "学习时间",
                        "未来七天优先为该薄弱学科分配学习时段。", "薄弱度较高，但近期学习时长占比仅" + Math.round(x.studyShare() * 100) + "%。", "HIGH"))
                .toList();
    }
}
