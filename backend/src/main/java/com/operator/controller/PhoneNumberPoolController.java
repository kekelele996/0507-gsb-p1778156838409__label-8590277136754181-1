package com.operator.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.operator.dto.Result;
import com.operator.entity.PhoneNumberPool;
import com.operator.entity.User;
import com.operator.mapper.PhoneNumberPoolMapper;
import com.operator.mapper.UserMapper;
import com.operator.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/pool")
@CrossOrigin
public class PhoneNumberPoolController {

    @Autowired
    private PhoneNumberPoolMapper poolMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private void checkAdmin(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("无权限");
        }
    }

    @GetMapping("/list")
    public Result<List<PhoneNumberPool>> getList(@RequestParam(required = false) String status) {
        QueryWrapper<PhoneNumberPool> wrapper = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        return Result.success(poolMapper.selectList(wrapper));
    }
    
    @GetMapping("/available")
    public Result<List<PhoneNumberPool>> getAvailable() {
        QueryWrapper<PhoneNumberPool> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "available");
        wrapper.last("LIMIT 50"); // Limit to 50 for selection
        return Result.success(poolMapper.selectList(wrapper));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody PhoneNumberPool pool, HttpServletRequest request) {
        checkAdmin(request);
        try {
            QueryWrapper<PhoneNumberPool> wrapper = new QueryWrapper<>();
            wrapper.eq("phone_number", pool.getPhoneNumber());
            if (poolMapper.selectCount(wrapper) > 0) {
                return Result.error("号码已存在");
            }
            pool.setStatus("available");
            poolMapper.insert(pool);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody PhoneNumberPool pool, HttpServletRequest request) {
        checkAdmin(request);
        try {
            poolMapper.updateById(pool);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        try {
            poolMapper.deleteById(id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
