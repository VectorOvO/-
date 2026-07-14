package com.smartstudy.task.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.common.security.CurrentUser;
import com.smartstudy.goal.mapper.LearningGoalMapper;
import com.smartstudy.record.mapper.StudyRecordMapper;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.factory.TaskFactory;
import com.smartstudy.task.mapper.StudyTaskMapper;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class TaskServiceStateTest {
    private final StudyTaskMapper mapper = mock(StudyTaskMapper.class);
    private final TaskService service = new TaskService(mapper, mock(TaskFactory.class), mock(SubjectMapper.class),
            mock(LearningGoalMapper.class), mock(StudyRecordMapper.class), mock(ApplicationEventPublisher.class));

    @BeforeEach
    void authenticate() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new CurrentUser(1L, "tester", "USER"), null, List.of()));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void completedTaskCannotStartAgain() {
        StudyTask task = new StudyTask();
        task.setId(1L);
        task.setUserId(1L);
        task.setStatus("COMPLETED");
        when(mapper.selectOne(any())).thenReturn(task);
        assertThatThrownBy(() -> service.transition(1L, "start")).isInstanceOf(BusinessException.class);
        verify(mapper, never()).updateById(any(StudyTask.class));
    }
}
