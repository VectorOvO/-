package com.smartstudy.goal.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.common.exception.ResourceNotFoundException;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.goal.dto.GoalRequest;
import com.smartstudy.goal.entity.GoalSubject;
import com.smartstudy.goal.entity.LearningGoal;
import com.smartstudy.goal.mapper.GoalSubjectMapper;
import com.smartstudy.goal.mapper.LearningGoalMapper;
import com.smartstudy.goal.vo.GoalVo;
import com.smartstudy.subject.entity.Subject;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.mapper.StudyTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalService {
    private final LearningGoalMapper mapper;
    private final GoalSubjectMapper relationMapper;
    private final SubjectMapper subjectMapper;
    private final StudyTaskMapper taskMapper;

    public List<GoalVo> list() {
        return mapper.selectList(new LambdaQueryWrapper<LearningGoal>()
                .eq(LearningGoal::getUserId, SecurityUtils.userId()).orderByDesc(LearningGoal::getCreatedAt)).stream()
                .map(this::toVo).toList();
    }

    public GoalVo detail(Long id) {
        return toVo(require(id));
    }

    @Transactional
    public GoalVo create(GoalRequest request) {
        validateSubjects(request);
        LearningGoal goal = new LearningGoal();
        apply(goal, request);
        goal.setUserId(SecurityUtils.userId());
        goal.setStatus("DRAFT");
        goal.setProgress(BigDecimal.ZERO);
        goal.setVersion(0);
        mapper.insert(goal);
        saveRelations(goal.getId(), request);
        return toVo(goal);
    }

    @Transactional
    public GoalVo update(Long id, GoalRequest request) {
        LearningGoal goal = require(id);
        if (List.of("COMPLETED", "CANCELLED").contains(goal.getStatus()))
            throw new BusinessException("已结束目标不能编辑");
        validateSubjects(request);
        apply(goal, request);
        mapper.updateById(goal);
        relationMapper.delete(new LambdaQueryWrapper<GoalSubject>().eq(GoalSubject::getGoalId, id));
        saveRelations(id, request);
        return toVo(goal);
    }

    @Transactional
    public GoalVo transition(Long id, String action) {
        LearningGoal goal = require(id);
        String next = switch (action) {
        case "activate", "resume" -> "ACTIVE";
        case "pause" -> "PAUSED";
        case "complete" -> "COMPLETED";
        case "cancel" -> "CANCELLED";
        default -> throw new BusinessException("未知目标操作");
        };
        if (List.of("COMPLETED", "CANCELLED").contains(goal.getStatus()) && !goal.getStatus().equals(next))
            throw new BusinessException("已结束目标不能再次流转");
        goal.setStatus(next);
        if ("COMPLETED".equals(next))
            goal.setProgress(new BigDecimal("100.00"));
        mapper.updateById(goal);
        return toVo(goal);
    }

    @Transactional
    public void recalculateProgress(Long goalId) {
        LearningGoal goal = mapper.selectById(goalId);
        if (goal == null)
            return;
        long total = taskMapper.selectCount(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getGoalId, goalId)
                .ne(StudyTask::getStatus, "CANCELLED"));
        long done = taskMapper.selectCount(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getGoalId, goalId)
                .eq(StudyTask::getStatus, "COMPLETED"));
        goal.setProgress(total == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(done * 100.0 / total).setScale(2, RoundingMode.HALF_UP));
        mapper.updateById(goal);
    }

    public LearningGoal require(Long id) {
        LearningGoal goal = mapper.selectOne(new LambdaQueryWrapper<LearningGoal>().eq(LearningGoal::getId, id)
                .eq(LearningGoal::getUserId, SecurityUtils.userId()));
        if (goal == null)
            throw new ResourceNotFoundException("学习目标不存在");
        return goal;
    }

    private GoalVo toVo(LearningGoal goal) {
        List<Long> ids = relationMapper
                .selectList(new LambdaQueryWrapper<GoalSubject>().eq(GoalSubject::getGoalId, goal.getId())).stream()
                .map(GoalSubject::getSubjectId).toList();
        return GoalVo.from(goal, ids);
    }

    private void validateSubjects(GoalRequest request) {
        for (var item : request.subjects()) {
            boolean owned = subjectMapper.exists(new LambdaQueryWrapper<Subject>().eq(Subject::getId, item.subjectId())
                    .eq(Subject::getUserId, SecurityUtils.userId()));
            if (!owned)
                throw new BusinessException("关联学科不存在或不属于当前用户");
        }
    }

    private void saveRelations(Long goalId, GoalRequest request) {
        request.subjects().forEach(item -> {
            GoalSubject relation = new GoalSubject();
            relation.setGoalId(goalId);
            relation.setSubjectId(item.subjectId());
            relation.setWeight(item.weight());
            relationMapper.insert(relation);
        });
    }

    private void apply(LearningGoal goal, GoalRequest request) {
        goal.setTitle(request.title());
        goal.setDescription(request.description());
        goal.setGoalType(request.goalType());
        goal.setTargetDate(request.targetDate());
        goal.setDailyMinutes(request.dailyMinutes());
    }
}
