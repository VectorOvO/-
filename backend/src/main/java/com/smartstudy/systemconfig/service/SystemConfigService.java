package com.smartstudy.systemconfig.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.smartstudy.systemconfig.entity.SystemConfig;
import com.smartstudy.systemconfig.mapper.SystemConfigMapper;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SystemConfigService {
    private final SystemConfigMapper mapper;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public double number(String key, double fallback) {
        try {
            return Double.parseDouble(cache.computeIfAbsent(key, k -> {
                SystemConfig c = mapper.selectOne(Wrappers.<SystemConfig> lambdaQuery()
                        .eq(SystemConfig::getConfigKey, k).eq(SystemConfig::getEnabled, true));
                return c == null ? String.valueOf(fallback) : c.getConfigValue();
            }));
        } catch (Exception e) {
            return fallback;
        }
    }

    public List<SystemConfig> list() {
        return mapper.selectList(null);
    }

    @Transactional
    public SystemConfig update(Long id, String value) {
        SystemConfig c = mapper.selectById(id);
        if (c == null)
            throw new com.smartstudy.common.exception.ResourceNotFoundException("配置不存在");
        c.setConfigValue(value);
        mapper.updateById(c);
        cache.remove(c.getConfigKey());
        return c;
    }
}
