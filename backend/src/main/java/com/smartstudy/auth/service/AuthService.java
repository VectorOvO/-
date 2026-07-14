package com.smartstudy.auth.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.smartstudy.auth.dto.*;
import com.smartstudy.auth.vo.LoginVo;
import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.common.security.*;
import com.smartstudy.user.entity.User;
import com.smartstudy.user.mapper.UserMapper;
import com.smartstudy.user.vo.UserVo;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper mapper;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @Transactional
    public UserVo register(RegisterRequest r) {
        if (!r.password().equals(r.confirmPassword()))
            throw new BusinessException("两次输入的密码不一致");
        if (mapper.exists(Wrappers.<User> lambdaQuery().eq(User::getUsername, r.username())))
            throw new BusinessException(4091, "用户名已存在");
        if (mapper.exists(Wrappers.<User> lambdaQuery().eq(User::getEmail, r.email())))
            throw new BusinessException(4092, "邮箱已被使用");
        User u = new User();
        u.setUsername(r.username());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setNickname(r.nickname());
        u.setEmail(r.email());
        u.setRole("USER");
        u.setStatus("ENABLED");
        u.setDailyAvailableMinutes(120);
        u.setVersion(0);
        mapper.insert(u);
        return UserVo.from(u);
    }

    @Transactional
    public LoginVo login(LoginRequest r) {
        User u = mapper.selectOne(Wrappers.<User> lambdaQuery().eq(User::getUsername, r.username()));
        if (u == null || !encoder.matches(r.password(), u.getPasswordHash()))
            throw new BusinessException(4011, "用户名或密码错误");
        if (!"ENABLED".equals(u.getStatus()))
            throw new BusinessException(4031, "账号已被禁用");
        u.setLastLoginAt(LocalDateTime.now());
        mapper.updateById(u);
        CurrentUser p = new CurrentUser(u.getId(), u.getUsername(), u.getRole());
        return new LoginVo(jwt.generate(p), "Bearer", 86400, UserVo.from(u));
    }

    public UserVo me() {
        return UserVo.from(require(SecurityUtils.userId()));
    }

    @Transactional
    public UserVo updateProfile(ProfileUpdateRequest r) {
        User u = require(SecurityUtils.userId());
        if (mapper.exists(Wrappers.<User> lambdaQuery().eq(User::getEmail, r.email()).ne(User::getId, u.getId())))
            throw new BusinessException("邮箱已被使用");
        u.setNickname(r.nickname());
        u.setEmail(r.email());
        u.setStudyStage(r.studyStage());
        u.setDailyAvailableMinutes(r.dailyAvailableMinutes());
        u.setAvatarUrl(r.avatarUrl());
        mapper.updateById(u);
        return UserVo.from(u);
    }

    @Transactional
    public void updatePassword(PasswordUpdateRequest r) {
        if (!r.newPassword().equals(r.confirmPassword()))
            throw new BusinessException("两次输入的新密码不一致");
        User u = require(SecurityUtils.userId());
        if (!encoder.matches(r.oldPassword(), u.getPasswordHash()))
            throw new BusinessException("原密码错误");
        u.setPasswordHash(encoder.encode(r.newPassword()));
        mapper.updateById(u);
    }

    private User require(Long id) {
        User u = mapper.selectById(id);
        if (u == null)
            throw new BusinessException("用户不存在");
        return u;
    }
}
