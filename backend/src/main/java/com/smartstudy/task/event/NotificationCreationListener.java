package com.smartstudy.task.event;

import com.smartstudy.notification.entity.Notification;
import com.smartstudy.notification.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationCreationListener {
    private final NotificationMapper mapper;

    @EventListener
    public void on(TaskCompletedEvent e) {
        Notification n = new Notification();
        n.setUserId(e.userId());
        n.setType("TASK_COMPLETED");
        n.setTitle("任务完成");
        n.setContent("已完成任务，学习" + e.actualMinutes() + "分钟。保持节奏！");
        n.setRelatedType("TASK");
        n.setRelatedId(e.taskId());
        n.setStatus("UNREAD");
        mapper.insert(n);
    }
}
