package com.smartstudy.task.event;

import com.smartstudy.recommendation.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecommendationTriggerListener {
    private final RecommendationService recommendations;

    @EventListener
    public void on(TaskCompletedEvent e) {
        try {
            recommendations.generateForUser(e.userId());
        } catch (Exception ex) {
            log.warn("任务完成后的推荐生成未成功，将由用户手动生成重试: {}", ex.getMessage());
        }
    }
}
