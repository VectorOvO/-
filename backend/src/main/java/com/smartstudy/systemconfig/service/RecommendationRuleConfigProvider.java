package com.smartstudy.systemconfig.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RecommendationRuleConfigProvider {
    private final SystemConfigService configs;

    public double completionRate() {
        return configs.number("recommendation.completion-rate-threshold", 0.6);
    }

    public double balanceGap() {
        return configs.number("recommendation.balance-gap-threshold", 0.15);
    }

    public int overdueCount() {
        return (int) configs.number("recommendation.overdue-count-threshold", 3);
    }

    public int deadlineDays() {
        return (int) configs.number("recommendation.deadline-days", 30);
    }

    public int fatigueMinutes() {
        return (int) configs.number("recommendation.fatigue-minutes", 180);
    }

    public double accuracy() {
        return configs.number("recommendation.accuracy-threshold", 0.65);
    }
}
