package com.smartstudy.task.event;

import com.smartstudy.goal.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GoalProgressUpdateListener {
    private final GoalService goals;

    @EventListener
    public void on(TaskCompletedEvent e) {
        if (e.goalId() != null)
            goals.recalculateProgress(e.goalId());
    }
}
