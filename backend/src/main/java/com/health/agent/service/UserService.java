package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.User;
import com.health.agent.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public User getByUsername(String username) {
        return lambdaQuery().eq(User::getUsername, username).one();
    }

    public boolean register(String username, String password, String email, String phone) {
        if (getByUsername(username) != null) return false;
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setEmail(email);
        user.setPhone(phone);
        user.setRole("user");
        return save(user);
    }

    public User login(String username, String password) {
        User user = getByUsername(username);
        if (user == null) return null;
        if (!encoder.matches(password, user.getPassword())) return null;
        return user;
    }
}
