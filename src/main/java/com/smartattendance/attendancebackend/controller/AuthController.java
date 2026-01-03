package com.smartattendance.attendancebackend.controller;

import com.smartattendance.attendancebackend.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Auth controller working";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String email,
            @RequestParam String password
    ) {
        authService.register(email, password);
        return "User registered";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password
    ) {
        return authService.login(email, password);
    }
}
