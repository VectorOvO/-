package com.smartstudy.plan.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartstudy.common.exception.*;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.goal.entity.*;
import com.smartstudy.goal.mapper.*;
import com.smartstudy.notification.entity.Notification;
import com.smartstudy.notification.mapper.NotificationMapper;
import com.smartstudy.plan.dto.PlanGenerateRequest;
import com.smartstudy.plan.entity.*;
import com.smartstudy.plan.generator.*;
import com.smartstudy.plan.mapper.*;
import com.smartstudy.plan.vo.PlanVo;
import com.smartstudy.subject.entity.Subject;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.task.dto.TaskRequest;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.factory.*;
import com.smartstudy.task.mapper.StudyTaskMapper;
import com.smartstudy.task.vo.TaskVo;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlanService {
    private final LearningPlanMapper mapper;
    private final PlanStageMapper stageMapper;
    private final LearningGoalMapper goalMapper;
    private final GoalSubjectMapper relationMapper;
    private final SubjectMapper subjectMapper;
    private final StudyTaskMapper taskMapper;
    private final NotificationMapper notificationMapper;
    private final PlanGeneratorFactory generators;
    private final TaskFactory taskFactory;

    @Transactional
    public Map<String, Object> generate(PlanGenerateRequest r) {
        Long uid = SecurityUtils.userId();
        LearningGoal goal = goalMapper.selectOne(new LambdaQueryWrapper<LearningGoal>()
                .eq(LearningGoal::getId, r.goalId()).eq(LearningGoal::getUserId, uid));
        if (goal == null)
            throw new ResourceNotFoundException("学习目标不存在");
        if (mapper.exists(new LambdaQueryWrapper<LearningPlan>().eq(LearningPlan::getGoalId, goal.getId())
                .eq(LearningPlan::getStatus, "ACTIVE")))
            throw new BusinessException("该目标已有活跃计划");
        List<PlanGenerationContext.WeightedSubject> subjects = new ArrayList<>();
        for (GoalSubject gs : relationMapper
                .selectList(new LambdaQueryWrapper<GoalSubject>().eq(GoalSubject::getGoalId, goal.getId()))) {
            Subject s = subjectMapper.selectById(gs.getSubjectId());
            if (s != null && s.getUserId().equals(uid))
                subjects.add(new PlanGenerationContext.WeightedSubject(s, gs.getWeight()));
        }
        PlanGenerationContext context = new PlanGenerationContext(goal, LocalDate.now(), r.targetDate(),
                r.dailyMinutes(), subjects);
        PlanBlueprint bp = generators.get(goal.getGoalType()).generate(context);
        LearningPlan p = new LearningPlan();
        p.setUserId(uid);
        p.setGoalId(goal.getId());
        p.setName(bp.planName());
        p.setPlanType(bp.planType());
        p.setStartDate(bp.startDate());
        p.setEndDate(bp.endDate());
        p.setTotalDays(bp.totalDays());
        p.setDailyMinutes(bp.dailyMinutes());
        p.setStatus("ACTIVE");
        p.setGenerationSource("RULE_ENGINE");
        mapper.insert(p);
        int taskCount = 0;
        for (var ss : bp.stages()) {
            PlanStage stage = new PlanStage();
            stage.setPlanId(p.getId());
            stage.setName(ss.name());
            stage.setDescription(ss.description());
            stage.setStageOrder(ss.order());
            stage.setStartDate(ss.startDate());
            stage.setEndDate(ss.endDate());
            stage.setTargetPercentage(BigDecimal.valueOf(ss.targetPercentage()));
            stageMapper.insert(stage);
            for (var ts : ss.tasks()) {
                TaskRequest tr = new TaskRequest(goal.getId(), p.getId(), stage.getId(), ts.subjectId(), ts.title(),
                        "由智能计划自动生成", ts.taskType(), ts.priority(), ts.plannedDate(), ts.plannedDate().atTime(23, 59),
                        ts.minutes());
                StudyTask t = taskFactory.creator(ts.taskType()).create(new TaskCreationCommand(uid, tr));
                taskMapper.insert(t);
                taskCount++;
            }
        }
        goal.setStatus("ACTIVE");
        goal.setTargetDate(r.targetDate());
        goal.setDailyMinutes(r.dailyMinutes());
        goalMapper.updateById(goal);
        Notification n = new Notification();
        n.setUserId(uid);
        n.setType("PLAN_GENERATED");
        n.setTitle("计划生成成功");
        n.setContent(bp.summary());
        n.setRelatedType("PLAN");
        n.setRelatedId(p.getId());
        n.setStatus("UNREAD");
        notificationMapper.insert(n);
        return Map.of("planId", p.getId(), "stageCount", bp.stages().size(), "taskCount", taskCount, "summary",
                bp.summary());
    }

    public List<PlanVo> list() {
        return mapper.selectList(new LambdaQueryWrapper<LearningPlan>()
                .eq(LearningPlan::getUserId, SecurityUtils.userId()).orderByDesc(LearningPlan::getCreatedAt)).stream()
                .map(this::toVo).toList();
    }

    public PlanVo detail(Long id) {
        return toVo(require(id));
    }

    public List<PlanVo.StageVo> stages(Long id) {
        require(id);
        return stageMapper.selectList(
                new LambdaQueryWrapper<PlanStage>().eq(PlanStage::getPlanId, id).orderByAsc(PlanStage::getStageOrder))
                .stream().map(PlanVo.StageVo::from).toList();
    }

    public List<TaskVo> tasks(Long id) {
        require(id);
        return taskMapper
                .selectList(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getPlanId, id)
                        .eq(StudyTask::getUserId, SecurityUtils.userId()).orderByAsc(StudyTask::getPlannedDate))
                .stream().map(TaskVo::from).toList();
    }

    private LearningPlan require(Long id) {
        LearningPlan p = mapper.selectOne(new LambdaQueryWrapper<LearningPlan>().eq(LearningPlan::getId, id)
                .eq(LearningPlan::getUserId, SecurityUtils.userId()));
        if (p == null)
            throw new ResourceNotFoundException("学习计划不存在");
        return p;
    }

    private PlanVo toVo(LearningPlan p) {
        List<PlanVo.StageVo> s = stages(p.getId());
        long count = taskMapper.selectCount(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getPlanId, p.getId()));
        return new PlanVo(p.getId(), p.getGoalId(), p.getName(), p.getPlanType(), p.getStartDate(), p.getEndDate(),
                p.getTotalDays(), p.getDailyMinutes(), p.getStatus(), s, count);
    }
}
