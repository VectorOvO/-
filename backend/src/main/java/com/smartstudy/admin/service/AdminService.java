package com.smartstudy.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstudy.admin.vo.SystemConfigVo;
import com.smartstudy.common.api.PageResponse;
import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.common.exception.ResourceNotFoundException;
import com.smartstudy.goal.mapper.LearningGoalMapper;
import com.smartstudy.record.entity.StudyRecord;
import com.smartstudy.record.mapper.StudyRecordMapper;
import com.smartstudy.systemconfig.service.SystemConfigService;
import com.smartstudy.task.entity.StudyTask;
import com.smartstudy.task.mapper.StudyTaskMapper;
import com.smartstudy.user.entity.User;
import com.smartstudy.user.mapper.UserMapper;
import com.smartstudy.user.vo.UserVo;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserMapper users;
    private final LearningGoalMapper goals;
    private final StudyTaskMapper tasks;
    private final StudyRecordMapper records;
    private final SystemConfigService configs;

    public PageResponse<UserVo> users(int page, int size, String keyword) {
        var query = new LambdaQueryWrapper<User>()
                .and(keyword != null && !keyword.isBlank(), q -> q.like(User::getUsername, keyword).or()
                        .like(User::getNickname, keyword).or().like(User::getEmail, keyword))
                .orderByDesc(User::getCreatedAt);
        var result = users.selectPage(new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100)), query);
        return PageResponse.of(result, result.getRecords().stream().map(UserVo::from).toList());
    }

    @Transactional
    public UserVo status(Long id, String status) {
        User user = users.selectById(id);
        if (user == null)
            throw new ResourceNotFoundException("用户不存在");
        if ("ADMIN".equals(user.getRole()) && "DISABLED".equals(status))
            throw new BusinessException("不能禁用管理员账号");
        user.setStatus(status);
        users.updateById(user);
        return UserVo.from(user);
    }

    public Map<String, Object> dashboard() {
        var since = LocalDate.now().minusDays(7).atStartOfDay();
        long active = records.selectList(new LambdaQueryWrapper<StudyRecord>().ge(StudyRecord::getCreatedAt, since))
                .stream().map(StudyRecord::getUserId).distinct().count();
        return Map.of("userCount", users.selectCount(null), "activeUserCount7Days", active, "goalCount",
                goals.selectCount(null), "taskCount", tasks.selectCount(null), "completedTaskCount",
                tasks.selectCount(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getStatus, "COMPLETED")), "status",
                "运行正常");
    }

    public List<SystemConfigVo> configs() {
        return configs.list().stream().map(SystemConfigVo::from).toList();
    }

    public SystemConfigVo update(Long id, String value) {
        return SystemConfigVo.from(configs.update(id, value));
    }
}
