package com.smartstudy.task.factory;

import com.smartstudy.task.dto.TaskRequest;
import com.smartstudy.task.entity.StudyTask;

public abstract class AbstractTaskCreator implements StudyTaskCreator {
    protected StudyTask base(TaskCreationCommand c) {
        TaskRequest r = c.request();
        StudyTask t = new StudyTask();
        t.setUserId(c.userId());
        t.setGoalId(r.goalId());
        t.setPlanId(r.planId());
        t.setStageId(r.stageId());
        t.setSubjectId(r.subjectId());
        t.setTitle(r.title());
        t.setDescription(r.description());
        t.setTaskType(r.taskType());
        t.setPriority(r.priority() == null ? "MEDIUM" : r.priority());
        t.setStatus("TODO");
        t.setPlannedDate(r.plannedDate());
        t.setDeadline(r.deadline());
        t.setEstimatedMinutes(r.estimatedMinutes());
        t.setActualMinutes(0);
        t.setVersion(0);
        return t;
    }
}
