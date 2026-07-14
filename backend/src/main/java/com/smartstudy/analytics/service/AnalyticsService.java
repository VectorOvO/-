package com.smartstudy.analytics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartstudy.analytics.mapper.AnalyticsMapper;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.goal.entity.LearningGoal;
import com.smartstudy.goal.mapper.LearningGoalMapper;
import com.smartstudy.recommendation.entity.Recommendation;
import com.smartstudy.recommendation.mapper.RecommendationMapper;
import com.smartstudy.record.entity.StudyRecord;
import com.smartstudy.record.mapper.StudyRecordMapper;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.mapper.StudyTaskMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final AnalyticsMapper analytics;
    private final StudyRecordMapper records;
    private final StudyTaskMapper tasks;
    private final LearningGoalMapper goals;
    private final RecommendationMapper recommendations;

    public Map<String, Object> dashboard() {
        Long uid = SecurityUtils.userId();
        LocalDate today = LocalDate.now();
        int todayMinutes = records.selectList(new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getUserId, uid)
                .eq(StudyRecord::getStudyDate, today)).stream().mapToInt(StudyRecord::getDurationMinutes).sum();
        long todayDone = tasks.selectCount(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getUserId, uid)
                .eq(StudyTask::getPlannedDate, today).eq(StudyTask::getStatus, "COMPLETED"));
        LocalDate week = today.minusDays(today.getDayOfWeek().getValue() - 1L);
        List<StudyTask> weekly = tasks.selectList(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getUserId, uid)
                .ge(StudyTask::getPlannedDate, week).ne(StudyTask::getStatus, "CANCELLED"));
        double rate = weekly.isEmpty() ? 0
                : weekly.stream().filter(x -> "COMPLETED".equals(x.getStatus())).count() * 100.0 / weekly.size();
        int weekMinutes = records.selectList(new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getUserId, uid)
                .ge(StudyRecord::getStudyDate, week)).stream().mapToInt(StudyRecord::getDurationMinutes).sum();
        long active = goals.selectCount(new LambdaQueryWrapper<LearningGoal>().eq(LearningGoal::getUserId, uid)
                .eq(LearningGoal::getStatus, "ACTIVE"));
        long unread = recommendations.selectCount(new LambdaQueryWrapper<Recommendation>()
                .eq(Recommendation::getUserId, uid).eq(Recommendation::getStatus, "UNREAD"));
        long overdue = tasks.selectCount(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getUserId, uid)
                .lt(StudyTask::getDeadline, LocalDateTime.now())
                .notIn(StudyTask::getStatus, List.of("COMPLETED", "CANCELLED")));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("todayStudyMinutes", todayMinutes);
        result.put("todayCompletedTasks", todayDone);
        result.put("studyStreakDays", streak(uid));
        result.put("weeklyCompletionRate", Math.round(rate * 100) / 100.0);
        result.put("weeklyStudyMinutes", weekMinutes);
        result.put("activeGoalCount", active);
        result.put("unreadRecommendationCount", unread);
        result.put("overdueTaskCount", overdue);
        return result;
    }

    public List<Map<String, Object>> trend(int days) {
        return analytics.studyTrend(SecurityUtils.userId(), Math.min(Math.max(days, 7), 30) - 1);
    }

    public List<Map<String, Object>> subjects() {
        return analytics.subjectDistribution(SecurityUtils.userId());
    }

    public Map<String, Object> tasks() {
        return Map.of("statusDistribution", analytics.taskDistribution(SecurityUtils.userId()), "weeklyCompletion",
                analytics.weeklyCompletion(SecurityUtils.userId()));
    }

    public List<Map<String, Object>> ranking() {
        return analytics.subjectRanking(SecurityUtils.userId());
    }

    public List<Map<String, Object>> goals() {
        return goals.selectList(new LambdaQueryWrapper<LearningGoal>()
                .eq(LearningGoal::getUserId, SecurityUtils.userId()).orderByDesc(LearningGoal::getCreatedAt)).stream()
                .map(g -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", g.getId());
                    map.put("title", g.getTitle());
                    map.put("progress", g.getProgress());
                    map.put("status", g.getStatus());
                    map.put("targetDate", g.getTargetDate());
                    return map;
                }).toList();
    }

    private int streak(Long uid) {
        Set<LocalDate> dates = new HashSet<>(records
                .selectList(new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getUserId, uid)
                        .le(StudyRecord::getStudyDate, LocalDate.now()))
                .stream().map(StudyRecord::getStudyDate).toList());
        int count = 0;
        LocalDate day = LocalDate.now();
        if (!dates.contains(day))
            day = day.minusDays(1);
        while (dates.contains(day)) {
            count++;
            day = day.minusDays(1);
        }
        return count;
    }
}
