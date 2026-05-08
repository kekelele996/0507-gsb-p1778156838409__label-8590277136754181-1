package com.operator.controller;

import com.operator.dto.LoginRequest;
import com.operator.dto.LoginResponse;
import com.operator.dto.RegisterRequest;
import com.operator.dto.Result;
import com.operator.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    
    public AuthController() {
        System.out.println("AuthController initialized with init-admin support");
    }
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    @PostMapping("/init-admin")
    public Result<Void> initAdmin() {
        try {
            authService.initAdmin();
            return Result.success("初始化成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /*
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest request) {
        try {
            authService.register(request);
            return Result.success("注册成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    */
}
