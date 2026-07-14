package com.smartstudy.task.event;

import java.math.BigDecimal;

public record TaskCompletedEvent(Long taskId, Long userId, Long goalId, Long subjectId, Integer actualMinutes,
        BigDecimal accuracyRate) {
}
