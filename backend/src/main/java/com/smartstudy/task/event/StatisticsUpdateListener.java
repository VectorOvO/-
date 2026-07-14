package com.smartstudy.task.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StatisticsUpdateListener {
    @EventListener
    public void on(TaskCompletedEvent e) {
        log.info("任务完成统计已实时反映，taskId={}, minutes={}", e.taskId(), e.actualMinutes());
    }
}
