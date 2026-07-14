package com.smartstudy.task.factory;

import com.smartstudy.task.entity.StudyTask;
import org.springframework.stereotype.Component;

@Component
public class DailyTaskCreator extends AbstractTaskCreator {
    public String type() {
        return "DAILY";
    }

    public StudyTask create(TaskCreationCommand c) {
        return base(c);
    }
}
