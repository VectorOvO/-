package com.smartstudy.recommendation.strategy;

public record RecommendationCandidate(Long goalId, String strategyCode, String type, String title, String content,
        String reason, String priority) {
}
