package com.smartstudy.recommendation.vo;

import com.smartstudy.recommendation.entity.Recommendation;
import java.time.LocalDateTime;

public record RecommendationVo(Long id, Long goalId, String strategyCode, String recommendationType, String title,
        String content, String reason, String priority, String status, LocalDateTime generatedAt,
        LocalDateTime expiresAt) {
    public static RecommendationVo from(Recommendation r) {
        return new RecommendationVo(r.getId(), r.getGoalId(), r.getStrategyCode(), r.getRecommendationType(),
                r.getTitle(), r.getContent(), r.getReason(), r.getPriority(), r.getStatus(), r.getGeneratedAt(),
                r.getExpiresAt());
    }
}
