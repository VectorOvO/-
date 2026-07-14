package com.smartstudy.subject.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.smartstudy.common.exception.ResourceNotFoundException;
import com.smartstudy.common.security.CurrentUser;
import com.smartstudy.subject.mapper.SubjectMapper;
import com.smartstudy.task.mapper.StudyTaskMapper;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class SubjectOwnershipTest {
    private final SubjectMapper mapper = mock(SubjectMapper.class);
    private final SubjectService service = new SubjectService(mapper, mock(StudyTaskMapper.class));

    @BeforeEach
    void authenticate() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new CurrentUser(1L, "owner", "USER"), null, List.of()));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void resourceOwnedByAnotherUserIsHiddenAsNotFound() {
        when(mapper.selectOne(any())).thenReturn(null);
        assertThatThrownBy(() -> service.require(99L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
