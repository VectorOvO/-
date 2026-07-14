package com.smartstudy.record.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartstudy.common.exception.*;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.record.dto.StudyRecordRequest;
import com.smartstudy.record.entity.StudyRecord;
import com.smartstudy.record.mapper.StudyRecordMapper;
import com.smartstudy.record.vo.StudyRecordVo;
import com.smartstudy.subject.entity.Subject;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.mapper.StudyTaskMapper;
import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudyRecordService {
    private final StudyRecordMapper mapper;
    private final SubjectMapper subjectMapper;
    private final StudyTaskMapper taskMapper;

    public List<StudyRecordVo> list(LocalDate start, LocalDate end, Long subjectId) {
        Long uid = SecurityUtils.userId();
        LambdaQueryWrapper<StudyRecord> q = new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getUserId, uid)
                .ge(start != null, StudyRecord::getStudyDate, start).le(end != null, StudyRecord::getStudyDate, end)
                .eq(subjectId != null, StudyRecord::getSubjectId, subjectId).orderByDesc(StudyRecord::getStudyDate)
                .orderByDesc(StudyRecord::getStartTime);
        return mapper.selectList(q).stream().map(StudyRecordVo::from).toList();
    }

    public List<StudyRecordVo> recent(int days) {
        return list(LocalDate.now().minusDays(Math.max(1, days) - 1L), LocalDate.now(), null);
    }

    @Transactional
    public StudyRecordVo create(StudyRecordRequest r) {
        validate(r);
        StudyRecord x = new StudyRecord();
        apply(x, r);
        x.setUserId(SecurityUtils.userId());
        mapper.insert(x);
        syncTask(x.getTaskId());
        return StudyRecordVo.from(x);
    }

    @Transactional
    public StudyRecordVo update(Long id, StudyRecordRequest r) {
        StudyRecord x = require(id);
        Long old = x.getTaskId();
        validate(r);
        apply(x, r);
        mapper.updateById(x);
        syncTask(old);
        syncTask(x.getTaskId());
        return StudyRecordVo.from(x);
    }

    @Transactional
    public void delete(Long id) {
        StudyRecord x = require(id);
        mapper.deleteById(id);
        syncTask(x.getTaskId());
    }

    private StudyRecord require(Long id) {
        StudyRecord r = mapper.selectOne(new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getId, id)
                .eq(StudyRecord::getUserId, SecurityUtils.userId()));
        if (r == null)
            throw new ResourceNotFoundException("学习记录不存在");
        return r;
    }

    private void validate(StudyRecordRequest r) {
        Long uid = SecurityUtils.userId();
        if (!subjectMapper.exists(
                new LambdaQueryWrapper<Subject>().eq(Subject::getId, r.subjectId()).eq(Subject::getUserId, uid)))
            throw new BusinessException("学科不存在或无权访问");
        if (r.startTime() != null && r.endTime() != null && !r.endTime().isAfter(r.startTime()))
            throw new BusinessException("结束时间必须晚于开始时间");
        if (r.taskId() != null && !taskMapper.exists(
                new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getId, r.taskId()).eq(StudyTask::getUserId, uid)))
            throw new BusinessException("任务不存在或无权访问");
    }

    private void apply(StudyRecord x, StudyRecordRequest r) {
        x.setTaskId(r.taskId());
        x.setSubjectId(r.subjectId());
        x.setStudyDate(r.studyDate());
        x.setStartTime(r.startTime());
        x.setEndTime(r.endTime());
        x.setDurationMinutes(r.durationMinutes());
        x.setAccuracyRate(r.accuracyRate());
        x.setConcentrationScore(r.concentrationScore());
        x.setDifficultyScore(r.difficultyScore());
        x.setNote(r.note());
    }

    private void syncTask(Long taskId) {
        if (taskId == null)
            return;
        StudyTask t = taskMapper.selectById(taskId);
        if (t == null)
            return;
        int total = mapper.selectList(new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getTaskId, taskId)).stream()
                .mapToInt(StudyRecord::getDurationMinutes).sum();
        t.setActualMinutes(total);
        taskMapper.updateById(t);
    }
}
