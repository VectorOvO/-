package com.smartstudy.recommendation.service;

import com.smartstudy.recommendation.strategy.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecommendationEngine {
    private final RecommendationStrategyRegistry registry;

    public List<RecommendationCandidate> run(RecommendationContext c) {
        return registry.all().stream().filter(x -> x.supports(c)).flatMap(x -> x.generate(c).stream()).toList();
    }
}
