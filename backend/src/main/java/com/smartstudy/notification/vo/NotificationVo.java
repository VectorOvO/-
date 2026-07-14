package com.smartstudy.notification.vo;

import com.smartstudy.notification.entity.Notification;
import java.time.LocalDateTime;

public record NotificationVo(Long id, String type, String title, String content, String relatedType, Long relatedId,
        String status, LocalDateTime createdAt, LocalDateTime readAt) {
    public static NotificationVo from(Notification n) {
        return new NotificationVo(n.getId(), n.getType(), n.getTitle(), n.getContent(), n.getRelatedType(),
                n.getRelatedId(), n.getStatus(), n.getCreatedAt(), n.getReadAt());
    }
}
