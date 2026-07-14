package com.smartstudy.subject.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.smartstudy.common.exception.*;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.subject.dto.SubjectRequest;
import com.smartstudy.subject.entity.Subject;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.subject.vo.SubjectVo;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.mapper.StudyTaskMapper;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectService {
    private final SubjectMapper mapper;
    private final StudyTaskMapper taskMapper;

    public List<SubjectVo> list() {
        return mapper.selectList(Wrappers.<Subject> lambdaQuery().eq(Subject::getUserId, SecurityUtils.userId())
                .orderByAsc(Subject::getSortOrder)).stream().map(SubjectVo::from).toList();
    }

    @Transactional
    public SubjectVo create(SubjectRequest r) {
        Subject s = new Subject();
        apply(s, r);
        s.setUserId(SecurityUtils.userId());
        if (s.getTargetLevel() == null)
            s.setTargetLevel(5);
        if (s.getCurrentLevel() == null)
            s.setCurrentLevel(3);
        if (s.getWeaknessLevel() == null)
            s.setWeaknessLevel(3);
        if (s.getColorTag() == null)
            s.setColorTag("#409EFF");
        if (s.getSortOrder() == null)
            s.setSortOrder(0);
        mapper.insert(s);
        return SubjectVo.from(s);
    }

    @Transactional
    public SubjectVo update(Long id, SubjectRequest r) {
        Subject s = require(id);
        apply(s, r);
        mapper.updateById(s);
        return SubjectVo.from(s);
    }

    @Transactional
    public void delete(Long id) {
        require(id);
        if (taskMapper.exists(Wrappers.<StudyTask> lambdaQuery().eq(StudyTask::getSubjectId, id)))
            throw new BusinessException("该学科已有学习任务，不能删除");
        mapper.deleteById(id);
    }

    public Subject require(Long id) {
        Subject s = mapper.selectOne(
                Wrappers.<Subject> lambdaQuery().eq(Subject::getId, id).eq(Subject::getUserId, SecurityUtils.userId()));
        if (s == null)
            throw new ResourceNotFoundException("学科不存在");
        return s;
    }

    private void apply(Subject s, SubjectRequest r) {
        s.setName(r.name());
        s.setCategory(r.category());
        s.setTargetLevel(r.targetLevel());
        s.setCurrentLevel(r.currentLevel());
        s.setWeaknessLevel(r.weaknessLevel());
        s.setColorTag(r.colorTag());
        s.setSortOrder(r.sortOrder());
    }
}
