package com.operator.service;

import com.operator.entity.Broadband;
import com.operator.entity.Order;
import com.operator.entity.User;
import com.operator.mapper.BroadbandMapper;
import com.operator.mapper.OrderMapper;
import com.operator.mapper.UserMapper;
import com.operator.utils.IdCardUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BroadbandService {
    
    @Autowired
    private BroadbandMapper broadbandMapper;
    
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private com.operator.mapper.PackageMapper packageMapper;

    public java.util.List<Broadband> getMyBroadbands(Long userId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Broadband> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");
        java.util.List<Broadband> list = broadbandMapper.selectList(wrapper);
        
        User user = userMapper.selectById(userId);
        for (Broadband item : list) {
            if (item.getRealName() == null && user != null) {
                item.setRealName(user.getRealName());
            }
            if (item.getIdCard() == null && user != null) {
                item.setIdCard(user.getIdCard());
            }
            if (item.getPackageId() != null) {
                com.operator.entity.Package pkg = packageMapper.selectById(item.getPackageId());
                if (pkg != null) {
                    item.setPackageName(pkg.getName());
                }
            }
        }
        return list;
    }

    public java.util.List<Broadband> getAllBroadbands() {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Broadband> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        java.util.List<Broadband> list = broadbandMapper.selectList(wrapper);

        for (Broadband item : list) {
            User user = userMapper.selectById(item.getUserId());
            if (item.getRealName() == null && user != null) {
                item.setRealName(user.getRealName());
            }
            if (item.getIdCard() == null && user != null) {
                item.setIdCard(user.getIdCard());
            }
            if (item.getPackageId() != null) {
                com.operator.entity.Package pkg = packageMapper.selectById(item.getPackageId());
                if (pkg != null) {
                    item.setPackageName(pkg.getName());
                }
            }
        }
        return list;
    }
    
    @Transactional
    public void applyBroadband(Long userId, String address, Long packageId, String realName, String idCard) {
        if (!IdCardUtil.isValid(idCard)) {
            throw new RuntimeException("身份证号格式不正确");
        }

        User user = userMapper.selectById(userId);
        // Remove validation as requested
        /*
        if (user.getIdCard() != null && !user.getIdCard().isEmpty()) {
            if (!user.getIdCard().equals(idCard)) {
                throw new RuntimeException("身份证号与实名认证信息不符");
            }
            if (!user.getRealName().equals(realName)) {
                throw new RuntimeException("姓名与实名认证信息不符");
            }
        } else {
            user.setRealName(realName);
            user.setIdCard(idCard);
            userMapper.updateById(user);
        }
        */
        if (user.getIdCard() == null || user.getIdCard().isEmpty()) {
            user.setRealName(realName);
            user.setIdCard(idCard);
            userMapper.updateById(user);
        }

        Broadband broadband = new Broadband();
        broadband.setUserId(userId);
        broadband.setAddress(address);
        broadband.setPackageId(packageId);
        broadband.setStatus("待安装");
        broadband.setCreateTime(LocalDateTime.now());
        broadbandMapper.insert(broadband);
        
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderType("宽带办理");
        order.setPackageId(packageId);
        order.setStatus("待审核");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);
    }
}
