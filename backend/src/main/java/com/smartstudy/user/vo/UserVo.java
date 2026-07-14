package com.smartstudy.user.vo;

import com.smartstudy.user.entity.User;
import java.time.LocalDateTime;

public record UserVo(Long id, String username, String nickname, String email, String role, String status,
        String studyStage, Integer dailyAvailableMinutes, String avatarUrl, LocalDateTime lastLoginAt,
        LocalDateTime createdAt) {
    public static UserVo from(User u) {
        return new UserVo(u.getId(), u.getUsername(), u.getNickname(), u.getEmail(), u.getRole(), u.getStatus(),
                u.getStudyStage(), u.getDailyAvailableMinutes(), u.getAvatarUrl(), u.getLastLoginAt(),
                u.getCreatedAt());
    }
}
