package com.smartstudy.task.factory;

import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.task.entity.StudyTask;
import org.springframework.stereotype.Component;

@Component
public class ReviewTaskCreator extends AbstractTaskCreator {
    public String type() {
        return "REVIEW";
    }

    public StudyTask create(TaskCreationCommand c) {
        if (c.request().subjectId() == null)
            throw new BusinessException("复习任务必须关联学科");
        StudyTask t = base(c);
        if (t.getDescription() == null)
            t.setDescription("复习薄弱知识点并整理错题");
        return t;
    }
}
