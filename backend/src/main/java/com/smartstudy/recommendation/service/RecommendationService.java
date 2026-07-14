package com.smartstudy.recommendation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.common.exception.ResourceNotFoundException;
import com.smartstudy.common.security.CurrentUser;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.goal.entity.LearningGoal;
import com.smartstudy.goal.mapper.LearningGoalMapper;
import com.smartstudy.notification.entity.Notification;
import com.smartstudy.notification.mapper.NotificationMapper;
import com.smartstudy.record.entity.StudyRecord;
import com.smartstudy.record.mapper.StudyRecordMapper;
import com.smartstudy.recommendation.entity.Recommendation;
import com.smartstudy.recommendation.mapper.RecommendationMapper;
import com.smartstudy.recommendation.strategy.RecommendationContext;
import com.smartstudy.recommendation.vo.RecommendationVo;
import com.smartstudy.subject.entity.Subject;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.mapper.StudyTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final RecommendationMapper mapper;
    private final RecommendationEngine engine;
    private final SubjectMapper subjectMapper;
    private final StudyTaskMapper taskMapper;
    private final StudyRecordMapper recordMapper;
    private final LearningGoalMapper goalMapper;
    private final NotificationMapper notificationMapper;

    @Transactional
    public int generate() {
        Long userId = SecurityUtils.userId();
        int count = 0;
        for (var candidate : engine.run(context(userId))) {
            boolean duplicate = mapper.exists(new LambdaQueryWrapper<Recommendation>()
                    .eq(Recommendation::getUserId, userId).eq(Recommendation::getStrategyCode, candidate.strategyCode())
                    .eq(Recommendation::getTitle, candidate.title())
                    .in(Recommendation::getStatus, List.of("UNREAD", "READ"))
                    .gt(Recommendation::getExpiresAt, LocalDateTime.now()));
            if (duplicate)
                continue;
            Recommendation recommendation = new Recommendation();
            recommendation.setUserId(userId);
            recommendation.setGoalId(candidate.goalId());
            recommendation.setStrategyCode(candidate.strategyCode());
            recommendation.setRecommendationType(candidate.type());
            recommendation.setTitle(candidate.title());
            recommendation.setContent(candidate.content());
            recommendation.setReason(candidate.reason());
            recommendation.setPriority(candidate.priority());
            recommendation.setStatus("UNREAD");
            recommendation.setGeneratedAt(LocalDateTime.now());
            recommendation.setExpiresAt(LocalDateTime.now().plusDays(7));
            mapper.insert(recommendation);
            Notification notice = new Notification();
            notice.setUserId(userId);
            notice.setType("RECOMMENDATION");
            notice.setTitle("生成新的学习建议");
            notice.setContent(recommendation.getTitle());
            notice.setRelatedType("RECOMMENDATION");
            notice.setRelatedId(recommendation.getId());
            notice.setStatus("UNREAD");
            notificationMapper.insert(notice);
            count++;
        }
        return count;
    }

    public List<RecommendationVo> list() {
        return mapper
                .selectList(
                        new LambdaQueryWrapper<Recommendation>().eq(Recommendation::getUserId, SecurityUtils.userId())
                                .orderByDesc(Recommendation::getGeneratedAt))
                .stream().map(RecommendationVo::from).toList();
    }

    public long unread() {
        return mapper.selectCount(new LambdaQueryWrapper<Recommendation>()
                .eq(Recommendation::getUserId, SecurityUtils.userId()).eq(Recommendation::getStatus, "UNREAD"));
    }

    @Transactional
    public RecommendationVo action(Long id, String action) {
        Recommendation recommendation = mapper.selectOne(new LambdaQueryWrapper<Recommendation>()
                .eq(Recommendation::getId, id).eq(Recommendation::getUserId, SecurityUtils.userId()));
        if (recommendation == null)
            throw new ResourceNotFoundException("推荐不存在");
        switch (action) {
        case "read" -> {
            recommendation.setStatus("READ");
            recommendation.setReadAt(LocalDateTime.now());
        }
        case "accept" -> {
            recommendation.setStatus("ACCEPTED");
            recommendation.setAcceptedAt(LocalDateTime.now());
        }
        case "ignore" -> recommendation.setStatus("IGNORED");
        default -> throw new BusinessException("未知推荐操作");
        }
        mapper.updateById(recommendation);
        return RecommendationVo.from(recommendation);
    }

    public void generateForUser(Long userId) {
        var previous = SecurityContextHolder.getContext().getAuthentication();
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(new CurrentUser(userId, "event", "USER"), null, List.of()));
            generate();
        } finally {
            SecurityContextHolder.getContext().setAuthentication(previous);
        }
    }

    private RecommendationContext context(Long userId) {
        LocalDate since = LocalDate.now().minusDays(6);
        List<Subject> subjects = subjectMapper
                .selectList(new LambdaQueryWrapper<Subject>().eq(Subject::getUserId, userId));
        List<StudyTask> tasks = taskMapper.selectList(new LambdaQueryWrapper<StudyTask>()
                .eq(StudyTask::getUserId, userId).ge(StudyTask::getPlannedDate, since));
        List<StudyRecord> records = recordMapper.selectList(new LambdaQueryWrapper<StudyRecord>()
                .eq(StudyRecord::getUserId, userId).ge(StudyRecord::getStudyDate, since));
        int totalMinutes = records.stream().mapToInt(StudyRecord::getDurationMinutes).sum();
        double weaknessSum = subjects.stream().mapToInt(Subject::getWeaknessLevel).sum();
        List<RecommendationContext.SubjectMetric> metrics = subjects.stream().map(subject -> {
            List<StudyTask> subjectTasks = tasks.stream()
                    .filter(task -> Objects.equals(task.getSubjectId(), subject.getId())).toList();
            double completion = subjectTasks.isEmpty() ? 1
                    : subjectTasks.stream().filter(task -> "COMPLETED".equals(task.getStatus())).count()
                            / (double) subjectTasks.size();
            List<StudyRecord> subjectRecords = records.stream()
                    .filter(record -> Objects.equals(record.getSubjectId(), subject.getId())).toList();
            int minutes = subjectRecords.stream().mapToInt(StudyRecord::getDurationMinutes).sum();
            double accuracy = subjectRecords.stream().filter(record -> record.getAccuracyRate() != null)
                    .mapToDouble(record -> record.getAccuracyRate().doubleValue() / 100).average().orElse(0);
            return new RecommendationContext.SubjectMetric(subject.getId(), subject.getName(),
                    subject.getWeaknessLevel(), completion, totalMinutes == 0 ? 0 : minutes / (double) totalMinutes,
                    weaknessSum == 0 ? 0 : subject.getWeaknessLevel() / weaknessSum, accuracy);
        }).toList();
        int overdue = taskMapper.selectCount(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getUserId, userId)
                .lt(StudyTask::getDeadline, LocalDateTime.now())
                .notIn(StudyTask::getStatus, List.of("COMPLETED", "CANCELLED"))).intValue();
        int maxSession = records.stream().mapToInt(StudyRecord::getDurationMinutes).max().orElse(0);
        List<RecommendationContext.GoalMetric> goalMetrics = goalMapper
                .selectList(new LambdaQueryWrapper<LearningGoal>().eq(LearningGoal::getUserId, userId)
                        .eq(LearningGoal::getStatus, "ACTIVE"))
                .stream().map(goal -> new RecommendationContext.GoalMetric(goal.getId(), goal.getTitle(),
                        goal.getTargetDate(), goal.getProgress().doubleValue()))
                .toList();
        return new RecommendationContext(userId, metrics, overdue, maxSession, goalMetrics);
    }
}
