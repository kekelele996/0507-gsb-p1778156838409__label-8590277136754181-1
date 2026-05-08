package com.operator.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.operator.dto.LoginRequest;
import com.operator.dto.LoginResponse;
import com.operator.dto.RegisterRequest;
import com.operator.entity.User;
import com.operator.mapper.UserMapper;
import com.operator.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public LoginResponse login(LoginRequest request) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", request.getUsername());
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        String encryptedPassword = DigestUtils.md5DigestAsHex(request.getPassword().getBytes());
        if (!user.getPassword().equals(encryptedPassword)) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        return response;
    }
    
    public void register(RegisterRequest request) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", request.getUsername());
        User existUser = userMapper.selectOne(wrapper);
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        wrapper = new QueryWrapper<>();
        wrapper.eq("phone", request.getPhone());
        existUser = userMapper.selectOne(wrapper);
        if (existUser != null) {
            throw new RuntimeException("手机号已注册");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(DigestUtils.md5DigestAsHex(request.getPassword().getBytes()));
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole("USER");
        user.setCreateTime(LocalDateTime.now());
        
        userMapper.insert(user);
    }
    
    public void initAdmin() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", "admin");
        if (userMapper.selectOne(wrapper) == null) {
            User user = new User();
            user.setUsername("admin");
            user.setPassword(DigestUtils.md5DigestAsHex("admin123".getBytes()));
            user.setRole("ADMIN");
            user.setPhone("13800000000");
            user.setCreateTime(LocalDateTime.now());
            userMapper.insert(user);
        }
        
        // Init user1 as well
        wrapper = new QueryWrapper<>();
        wrapper.eq("username", "user1");
        if (userMapper.selectOne(wrapper) == null) {
            User user = new User();
            user.setUsername("user1");
            user.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
            user.setRole("USER");
            user.setPhone("13900000001");
            user.setCreateTime(LocalDateTime.now());
            userMapper.insert(user);
        }
    }
}
