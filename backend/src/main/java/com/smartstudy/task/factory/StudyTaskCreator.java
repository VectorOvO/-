package com.smartstudy.task.factory;

import com.smartstudy.task.entity.StudyTask;

public interface StudyTaskCreator {
    String type();

    StudyTask create(TaskCreationCommand command);
}
