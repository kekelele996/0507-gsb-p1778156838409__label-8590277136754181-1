package com.operator;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.operator.mapper")
public class OperatorOnlineApplication {
    public static void main(String[] args) {
        String profile = System.getProperty("spring.profiles.active");
        if (profile == null || profile.isEmpty()) {
            System.setProperty("spring.profiles.active", "docker");
        }
        SpringApplication.run(OperatorOnlineApplication.class, args);
    }
}
