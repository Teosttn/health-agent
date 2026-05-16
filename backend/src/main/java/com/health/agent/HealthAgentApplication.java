package com.health.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.health.agent.mapper")
public class HealthAgentApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthAgentApplication.class, args);
    }
}
