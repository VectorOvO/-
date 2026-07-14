package com.smartstudy.task.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstudy.common.api.PageResponse;
import com.smartstudy.common.exception.*;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.goal.entity.LearningGoal;
import com.smartstudy.goal.mapper.LearningGoalMapper;
import com.smartstudy.record.entity.StudyRecord;
import com.smartstudy.record.mapper.StudyRecordMapper;
import com.smartstudy.subject.entity.Subject;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.task.dto.*;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.event.TaskCompletedEvent;
import com.smartstudy.task.factory.*;
import com.smartstudy.task.mapper.StudyTaskMapper;
import com.smartstudy.task.vo.TaskVo;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final StudyTaskMapper mapper;
    private final TaskFactory factory;
    private final SubjectMapper subjectMapper;
    private final LearningGoalMapper goalMapper;
    private final StudyRecordMapper recordMapper;
    private final ApplicationEventPublisher publisher;

    public PageResponse<TaskVo> page(int page, int size, LocalDate date, Long subjectId, String status,
            String priority) {
        size = Math.min(Math.max(size, 1), 100);
        LambdaQueryWrapper<StudyTask> q = new LambdaQueryWrapper<StudyTask>()
                .eq(StudyTask::getUserId, SecurityUtils.userId()).eq(date != null, StudyTask::getPlannedDate, date)
                .eq(subjectId != null, StudyTask::getSubjectId, subjectId)
                .eq(status != null && !status.isBlank(), StudyTask::getStatus, status)
                .eq(priority != null && !priority.isBlank(), StudyTask::getPriority, priority)
                .orderByAsc(StudyTask::getPlannedDate).orderByDesc(StudyTask::getPriority);
        IPage<StudyTask> p = mapper.selectPage(new Page<>(Math.max(page, 1), size), q);
        return PageResponse.of(p, p.getRecords().stream().map(TaskVo::from).toList());
    }

    public List<TaskVo> today() {
        return listBy(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getUserId, SecurityUtils.userId())
                .eq(StudyTask::getPlannedDate, LocalDate.now()).ne(StudyTask::getStatus, "CANCELLED"));
    }

    public List<TaskVo> upcoming() {
        return listBy(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getUserId, SecurityUtils.userId())
                .ge(StudyTask::getDeadline, LocalDateTime.now())
                .le(StudyTask::getDeadline, LocalDateTime.now().plusDays(7))
                .notIn(StudyTask::getStatus, List.of("COMPLETED", "CANCELLED")));
    }

    public List<TaskVo> overdue() {
        return listBy(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getUserId, SecurityUtils.userId())
                .lt(StudyTask::getDeadline, LocalDateTime.now())
                .notIn(StudyTask::getStatus, List.of("COMPLETED", "CANCELLED")));
    }

    public TaskVo detail(Long id) {
        return TaskVo.from(require(id));
    }

    @Transactional
    public TaskVo create(TaskRequest r) {
        validateLinks(r);
        StudyTask t = factory.creator(r.taskType()).create(new TaskCreationCommand(SecurityUtils.userId(), r));
        mapper.insert(t);
        return TaskVo.from(t);
    }

    @Transactional
    public TaskVo update(Long id, TaskRequest r) {
        StudyTask old = require(id);
        if ("COMPLETED".equals(old.getStatus()) || "CANCELLED".equals(old.getStatus()))
            throw new BusinessException("已结束任务不能编辑");
        validateLinks(r);
        StudyTask next = factory.creator(r.taskType()).create(new TaskCreationCommand(SecurityUtils.userId(), r));
        next.setId(old.getId());
        next.setStatus(old.getStatus());
        next.setActualMinutes(old.getActualMinutes());
        next.setVersion(old.getVersion());
        mapper.updateById(next);
        return TaskVo.from(next);
    }

    @Transactional
    public void delete(Long id) {
        StudyTask t = require(id);
        if ("COMPLETED".equals(t.getStatus()))
            throw new BusinessException("已完成任务不能删除");
        mapper.deleteById(id);
    }

    @Transactional
    public TaskVo transition(Long id, String action) {
        StudyTask t = require(id);
        switch (action) {
        case "start" -> {
            if (!"TODO".equals(t.getStatus()) && !"OVERDUE".equals(t.getStatus()))
                throw new BusinessException("仅待办或延期任务可以开始");
            t.setStatus("IN_PROGRESS");
        }
        case "cancel" -> {
            if ("COMPLETED".equals(t.getStatus()))
                throw new BusinessException("已完成任务不能取消");
            t.setStatus("CANCELLED");
        }
        case "reopen" -> {
            if (!List.of("COMPLETED", "CANCELLED", "OVERDUE").contains(t.getStatus()))
                throw new BusinessException("当前状态不能重新打开");
            t.setStatus("TODO");
            t.setCompletedAt(null);
        }
        default -> throw new BusinessException("未知任务操作");
        }
        mapper.updateById(t);
        return TaskVo.from(t);
    }

    @Transactional
    public TaskVo complete(Long id, TaskCompleteRequest r) {
        StudyTask t = require(id);
        if (!List.of("TODO", "IN_PROGRESS", "OVERDUE").contains(t.getStatus()))
            throw new BusinessException("当前任务不能完成");
        t.setStatus("COMPLETED");
        t.setActualMinutes(r.actualMinutes());
        t.setCompletionQuality(r.completionQuality());
        t.setAccuracyRate(r.accuracyRate());
        t.setDifficultyScore(r.difficultyScore());
        t.setCompletionNote(r.note());
        t.setCompletedAt(LocalDateTime.now());
        mapper.updateById(t);
        if (t.getSubjectId() != null
                && !recordMapper.exists(new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getTaskId, t.getId()))) {
            StudyRecord rec = new StudyRecord();
            rec.setUserId(t.getUserId());
            rec.setTaskId(t.getId());
            rec.setSubjectId(t.getSubjectId());
            rec.setStudyDate(LocalDate.now());
            rec.setDurationMinutes(r.actualMinutes());
            rec.setAccuracyRate(r.accuracyRate());
            rec.setDifficultyScore(r.difficultyScore());
            rec.setConcentrationScore(r.completionQuality());
            rec.setNote(r.note());
            recordMapper.insert(rec);
        }
        publisher.publishEvent(new TaskCompletedEvent(t.getId(), t.getUserId(), t.getGoalId(), t.getSubjectId(),
                t.getActualMinutes(), t.getAccuracyRate()));
        return TaskVo.from(t);
    }

    public StudyTask require(Long id) {
        StudyTask t = mapper.selectOne(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getId, id)
                .eq(StudyTask::getUserId, SecurityUtils.userId()));
        if (t == null)
            throw new ResourceNotFoundException("学习任务不存在");
        return t;
    }

    private List<TaskVo> listBy(LambdaQueryWrapper<StudyTask> q) {
        return mapper.selectList(q.orderByAsc(StudyTask::getDeadline)).stream().map(TaskVo::from).toList();
    }

    private void validateLinks(TaskRequest r) {
        Long uid = SecurityUtils.userId();
        if (r.subjectId() != null && !subjectMapper.exists(
                new LambdaQueryWrapper<Subject>().eq(Subject::getId, r.subjectId()).eq(Subject::getUserId, uid)))
            throw new BusinessException("学科不存在或无权访问");
        if (r.goalId() != null && !goalMapper.exists(new LambdaQueryWrapper<LearningGoal>()
                .eq(LearningGoal::getId, r.goalId()).eq(LearningGoal::getUserId, uid)))
            throw new BusinessException("目标不存在或无权访问");
    }
}
