package com.smartstudy.task.factory;

import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.task.entity.StudyTask;
import org.springframework.stereotype.Component;

@Component
public class ExamTaskCreator extends AbstractTaskCreator {
    public String type() {
        return "EXAM";
    }

    public StudyTask create(TaskCreationCommand c) {
        if (c.request().deadline() == null)
            throw new BusinessException("考试任务必须设置截止时间");
        StudyTask t = base(c);
        if ("LOW".equals(t.getPriority()) || "MEDIUM".equals(t.getPriority()))
            t.setPriority("HIGH");
        return t;
    }
}
