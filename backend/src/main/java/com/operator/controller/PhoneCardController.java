package com.operator.controller;

import com.operator.dto.Result;
import com.operator.entity.PhoneCard;
import com.operator.service.PhoneCardService;
import com.operator.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/phone-card")
@CrossOrigin
public class PhoneCardController {
    
    @Autowired
    private PhoneCardService phoneCardService;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private com.operator.mapper.UserMapper userMapper;

    @GetMapping("/list")
    public Result<List<PhoneCard>> list(HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            com.operator.entity.User user = userMapper.selectById(userId);
            List<PhoneCard> list;
            if (user != null && "ADMIN".equalsIgnoreCase(user.getRole())) {
                list = phoneCardService.getAllCards();
            } else {
                list = phoneCardService.getMyCards(userId);
            }
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/open")
    public Result<Void> openCard(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            String phoneNumber = (String) request.get("phoneNumber");
            Long packageId = Long.valueOf(request.get("packageId").toString());
            String realName = (String) request.get("realName");
            String idCard = (String) request.get("idCard");
            
            phoneCardService.openCard(userId, phoneNumber, packageId, realName, idCard);
            return Result.success("手机号已成功开通", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/cancel")
    public Result<Void> cancelCard(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            Long phoneCardId = Long.valueOf(request.get("phoneCardId").toString());
            String realName = (String) request.get("realName");
            String idCard = (String) request.get("idCard");
            
            phoneCardService.cancelCard(userId, phoneCardId, realName, idCard);
            return Result.success("手机卡已成功注销", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/change-package")
    public Result<Void> changePackage(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            Long phoneCardId = Long.valueOf(request.get("phoneCardId").toString());
            Long packageId = Long.valueOf(request.get("packageId").toString());
            
            phoneCardService.changePackage(userId, phoneCardId, packageId);
            return Result.success("套餐已成功变更", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
