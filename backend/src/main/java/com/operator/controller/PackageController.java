package com.operator.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.operator.dto.Result;
import com.operator.entity.Package;
import com.operator.entity.User;
import com.operator.mapper.PackageMapper;
import com.operator.mapper.UserMapper;
import com.operator.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/package")
@CrossOrigin
public class PackageController {
    
    @Autowired
    private PackageMapper packageMapper;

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
    public Result<List<Package>> getPackages(@RequestParam(required = false) String type) {
        QueryWrapper<Package> wrapper = new QueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq("type", type);
        }
        List<Package> packages = packageMapper.selectList(wrapper);
        return Result.success(packages);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Package pkg, HttpServletRequest request) {
        checkAdmin(request);
        try {
            packageMapper.insert(pkg);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Package pkg, HttpServletRequest request) {
        checkAdmin(request);
        try {
            packageMapper.updateById(pkg);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        try {
            packageMapper.deleteById(id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
