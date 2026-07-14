package com.smartstudy.recommendation.strategy;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class RecommendationStrategyRegistry {
    private final List<RecommendationStrategy> strategies;

    public RecommendationStrategyRegistry(List<RecommendationStrategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }

    public List<RecommendationStrategy> all() {
        return strategies;
    }
}
