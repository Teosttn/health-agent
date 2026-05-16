package com.health.agent.controller;

import com.health.agent.entity.User;
import com.health.agent.service.UserService;
import com.health.agent.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        Map<String, Object> res = new HashMap<>();
        User user = userService.login(body.get("username"), body.get("password"));
        if (user == null) {
            res.put("success", false);
            res.put("message", "用户名或密码错误");
            return res;
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        res.put("success", true);
        res.put("token", token);
        res.put("userId", user.getId());
        res.put("username", user.getUsername());
        res.put("role", user.getRole());
        return res;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        Map<String, Object> res = new HashMap<>();
        boolean ok = userService.register(
            body.get("username"), body.get("password"),
            body.get("email"), body.get("phone")
        );
        res.put("success", ok);
        res.put("message", ok ? "注册成功" : "用户名已存在");
        return res;
    }

@GetMapping("/me")
    public Map<String, Object> me(@RequestHeader("Authorization") String auth) {
        Map<String, Object> res = new HashMap<>();
        String token = auth.replace("Bearer ", "");
        if (!jwtUtil.isValid(token)) {
            res.put("success", false);
            return res;
        }
        Long userId = jwtUtil.getUserId(token);
        User user = userService.getById(userId);
        res.put("success", true);
        res.put("userId", user.getId());
        res.put("username", user.getUsername());
        res.put("role", user.getRole());
        return res;
    }
}
