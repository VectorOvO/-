package com.smartstudy.notification.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartstudy.common.exception.ResourceNotFoundException;
import com.smartstudy.common.security.SecurityUtils;
import com.smartstudy.notification.entity.Notification;
import com.smartstudy.notification.mapper.NotificationMapper;
import com.smartstudy.notification.vo.NotificationVo;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationMapper mapper;

    public List<NotificationVo> list() {
        return mapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, SecurityUtils.userId()).orderByDesc(Notification::getCreatedAt)).stream()
                .map(NotificationVo::from).toList();
    }

    public long unread() {
        return mapper.selectCount(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, SecurityUtils.userId()).eq(Notification::getStatus, "UNREAD"));
    }

    @Transactional
    public NotificationVo read(Long id) {
        Notification n = mapper.selectOne(new LambdaQueryWrapper<Notification>().eq(Notification::getId, id)
                .eq(Notification::getUserId, SecurityUtils.userId()));
        if (n == null)
            throw new ResourceNotFoundException("通知不存在");
        n.setStatus("READ");
        n.setReadAt(LocalDateTime.now());
        mapper.updateById(n);
        return NotificationVo.from(n);
    }

    @Transactional
    public void readAll() {
        List<Notification> list = mapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, SecurityUtils.userId()).eq(Notification::getStatus, "UNREAD"));
        list.forEach(n -> {
            n.setStatus("READ");
            n.setReadAt(LocalDateTime.now());
            mapper.updateById(n);
        });
    }
}
