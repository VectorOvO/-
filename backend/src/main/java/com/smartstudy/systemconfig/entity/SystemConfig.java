package com.smartstudy.systemconfig.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("system_config")
public class SystemConfig {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String configKey;
    private String configValue;
    private String valueType;
    private String description;
    private Boolean enabled;
    private LocalDateTime updatedAt;
}
