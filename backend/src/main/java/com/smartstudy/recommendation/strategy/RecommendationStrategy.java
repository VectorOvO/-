package com.smartstudy.recommendation.strategy;

import java.util.List;

public interface RecommendationStrategy {
    String getCode();

    boolean supports(RecommendationContext context);

    List<RecommendationCandidate> generate(RecommendationContext context);
}
