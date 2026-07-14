package com.smartstudy.task.factory;

import com.smartstudy.task.entity.StudyTask;
import org.springframework.stereotype.Component;

@Component
public class MilestoneTaskCreator extends AbstractTaskCreator {
    public String type() {
        return "MILESTONE";
    }

    public StudyTask create(TaskCreationCommand c) {
        StudyTask t = base(c);
        t.setPriority("HIGH");
        return t;
    }
}
