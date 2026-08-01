package com.example.expensetracker.controller;

import com.example.expensetracker.entity.User;
import com.example.expensetracker.service.JwtService;
import com.example.expensetracker.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> signup(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || username.isBlank() || password == null || password.length() < 4) {
            throw new IllegalArgumentException("Username is required and password must have at least 4 characters");
        }
        User user = userService.register(username.trim(), password);
        return Map.of("message", "Account created", "username", user.getUsername());
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> body) {
        User user = userService.findByUsername(body.get("username"));
        if (!userService.passwordMatches(body.get("password"), user)) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        return Map.of("token", jwtService.generateToken(user.getUsername()));
    }
}
