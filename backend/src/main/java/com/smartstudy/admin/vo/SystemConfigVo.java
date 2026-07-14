package com.smartstudy.admin.vo;

import com.smartstudy.systemconfig.entity.SystemConfig;
import java.time.LocalDateTime;

public record SystemConfigVo(Long id, String configKey, String configValue, String valueType, String description,
        Boolean enabled, LocalDateTime updatedAt) {
    public static SystemConfigVo from(SystemConfig config) {
        return new SystemConfigVo(config.getId(), config.getConfigKey(), config.getConfigValue(), config.getValueType(),
                config.getDescription(), config.getEnabled(), config.getUpdatedAt());
    }
}
