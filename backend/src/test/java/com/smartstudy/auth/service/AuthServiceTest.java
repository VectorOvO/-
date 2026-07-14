package com.smartstudy.auth.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.smartstudy.auth.dto.LoginRequest;
import com.smartstudy.auth.dto.RegisterRequest;
import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.common.security.JwtService;
import com.smartstudy.user.entity.User;
import com.smartstudy.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {
    @Test
    void duplicateUsernameIsRejected() {
        UserMapper mapper = mock(UserMapper.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(mapper.exists(any())).thenReturn(true);
        AuthService service = new AuthService(mapper, encoder, mock(JwtService.class));
        assertThatThrownBy(
                () -> service.register(new RegisterRequest("tester", "Password1!", "Password1!", "测试", "a@test.com")))
                        .isInstanceOf(BusinessException.class);
    }

    @Test
    void wrongPasswordIsRejected() {
        UserMapper mapper = mock(UserMapper.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        User user = new User();
        user.setPasswordHash("hash");
        when(mapper.selectOne(any())).thenReturn(user);
        when(encoder.matches(any(), any())).thenReturn(false);
        AuthService service = new AuthService(mapper, encoder, mock(JwtService.class));
        assertThatThrownBy(() -> service.login(new LoginRequest("demo", "wrong")))
                .isInstanceOf(BusinessException.class);
    }
}
