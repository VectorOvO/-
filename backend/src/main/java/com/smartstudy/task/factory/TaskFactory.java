package com.smartstudy.task.factory;

import com.smartstudy.common.exception.BusinessException;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class TaskFactory {
    private final Map<String, StudyTaskCreator> creators;

    public TaskFactory(List<StudyTaskCreator> list) {
        creators = new HashMap<>();
        list.forEach(x -> creators.put(x.type(), x));
    }

    public StudyTaskCreator creator(String type) {
        StudyTaskCreator c = creators.get(type);
        if (c == null)
            throw new BusinessException("不支持的任务类型");
        return c;
    }
}
