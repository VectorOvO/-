package com.smartstudy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@MapperScan("com.smartstudy.**.mapper")
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class SmartStudyApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartStudyApplication.class, args);
    }
}
