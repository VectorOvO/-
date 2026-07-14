package com.smartstudy.task.factory;

import static org.assertj.core.api.Assertions.assertThat;

import com.smartstudy.task.dto.TaskRequest;
import java.time.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class TaskFactoryTest {
    @Test
    void selectsCreatorAndAppliesExamDefaults() {
        TaskFactory factory = new TaskFactory(List.of(new DailyTaskCreator(), new ReviewTaskCreator(),
                new ExamTaskCreator(), new MilestoneTaskCreator()));
        TaskRequest request = new TaskRequest(null, null, null, 1L, "模拟考试", null, "EXAM", "LOW", LocalDate.now(),
                LocalDateTime.now().plusDays(1), 120);
        var task = factory.creator("EXAM").create(new TaskCreationCommand(1L, request));
        assertThat(task.getTaskType()).isEqualTo("EXAM");
        assertThat(task.getPriority()).isEqualTo("HIGH");
    }
}
