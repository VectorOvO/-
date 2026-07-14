package com.smartstudy.common.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.smartstudy.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DemoPasswordInitializer implements ApplicationRunner {
    private final UserMapper mapper;
    private final PasswordEncoder encoder;

    public void run(ApplicationArguments args) {
        set("demo", "Demo@123456");
        set("admin", "Admin@123456");
    }

    private void set(String username, String raw) {
        var u = mapper.selectOne(Wrappers.<com.smartstudy.user.entity.User> lambdaQuery()
                .eq(com.smartstudy.user.entity.User::getUsername, username));
        if (u != null && !encoder.matches(raw, u.getPasswordHash())) {
            u.setPasswordHash(encoder.encode(raw));
            mapper.updateById(u);
        }
    }
}
