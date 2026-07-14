package com.smartstudy.task.event;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.smartstudy.goal.service.GoalService;
import com.smartstudy.notification.entity.Notification;
import com.smartstudy.notification.mapper.NotificationMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TaskEventListenerTest {
    @Test
    void eventCreatesNotificationAndUpdatesGoalProgress() {
        NotificationMapper notifications = mock(NotificationMapper.class);
        GoalService goals = mock(GoalService.class);
        TaskCompletedEvent event = new TaskCompletedEvent(9L, 1L, 3L, 2L, 60, new BigDecimal("80"));
        new NotificationCreationListener(notifications).on(event);
        new GoalProgressUpdateListener(goals).on(event);
        verify(notifications).insert(any(Notification.class));
        verify(goals).recalculateProgress(3L);
    }
}
