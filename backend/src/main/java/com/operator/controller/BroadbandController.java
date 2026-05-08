package com.operator.controller;

import com.operator.dto.Result;
import com.operator.service.BroadbandService;
import com.operator.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/broadband")
@CrossOrigin
public class BroadbandController {
    
    @Autowired
    private BroadbandService broadbandService;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private com.operator.mapper.UserMapper userMapper;

    @GetMapping("/list")
    public Result<java.util.List<com.operator.entity.Broadband>> list(HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            com.operator.entity.User user = userMapper.selectById(userId);
            java.util.List<com.operator.entity.Broadband> list;
            if (user != null && "ADMIN".equalsIgnoreCase(user.getRole())) {
                list = broadbandService.getAllBroadbands();
            } else {
                list = broadbandService.getMyBroadbands(userId);
            }
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/apply")
    public Result<Void> applyBroadband(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            String address = (String) request.get("address");
            Long packageId = Long.valueOf(request.get("packageId").toString());
            String realName = (String) request.get("realName");
            String idCard = (String) request.get("idCard");
            
            broadbandService.applyBroadband(userId, address, packageId, realName, idCard);
            return Result.success("宽带业务已成功办理", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
