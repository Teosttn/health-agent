package com.health.agent.config;

import com.health.agent.entity.User;
import com.health.agent.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PasswordMigrationRunner implements ApplicationRunner {

    @Autowired
    private UserService userService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public void run(ApplicationArguments args) {
        List<User> users = userService.list();
        for (User user : users) {
            String pwd = user.getPassword();
            // 如果不是 BCrypt 格式就重新加密
            if (pwd != null && !pwd.startsWith("$2a$") && !pwd.startsWith("$2b$")) {
                user.setPassword(encoder.encode(pwd));
                userService.updateById(user);
                System.out.println("Migrated password for: " + user.getUsername());
            }
        }
    }
}
