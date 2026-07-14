package com.smartstudy.recommendation.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.smartstudy.systemconfig.service.RecommendationRuleConfigProvider;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecommendationStrategyTest {
    private RecommendationContext context(double completion, double share, double expected, int weakness) {
        return new RecommendationContext(1L,
                List.of(new RecommendationContext.SubjectMetric(1L, "高等数学", weakness, completion, share, expected, .8)),
                0, 60, List.of(new RecommendationContext.GoalMetric(1L, "考试", LocalDate.now().plusDays(100), 50)));
    }

    @Test
    void completionRateTriggersOnlyBelowThreshold() {
        var config = mock(RecommendationRuleConfigProvider.class);
        when(config.completionRate()).thenReturn(.6);
        var strategy = new CompletionRateRecommendationStrategy(config);
        assertThat(strategy.generate(context(.5, .2, .2, 3))).hasSize(1);
        assertThat(strategy.supports(context(.8, .2, .2, 3))).isFalse();
    }

    @Test
    void studyBalanceUsesWeaknessAndShareGap() {
        var config = mock(RecommendationRuleConfigProvider.class);
        when(config.balanceGap()).thenReturn(.15);
        var strategy = new StudyBalanceRecommendationStrategy(config);
        assertThat(strategy.generate(context(.8, .05, .35, 5))).hasSize(1);
        assertThat(strategy.supports(context(.8, .30, .35, 5))).isFalse();
    }

    @Test
    void registryAllowsAddingStrategyWithoutChangingExistingOnes() {
        RecommendationStrategy custom = mock(RecommendationStrategy.class);
        var registry = new RecommendationStrategyRegistry(List.of(custom));
        assertThat(registry.all()).containsExactly(custom);
    }
}
