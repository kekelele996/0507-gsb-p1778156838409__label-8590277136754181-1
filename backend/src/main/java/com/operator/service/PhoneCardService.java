package com.operator.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.operator.entity.Order;
import com.operator.entity.PhoneCard;
import com.operator.entity.User;
import com.operator.mapper.OrderMapper;
import com.operator.mapper.PhoneCardMapper;
import com.operator.mapper.PhoneNumberPoolMapper;
import com.operator.mapper.UserMapper;
import com.operator.utils.IdCardUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operator.entity.PhoneNumberPool;
import java.time.LocalDateTime;

import java.util.List;

@Service
public class PhoneCardService {
    
    @Autowired
    private PhoneCardMapper phoneCardMapper;

    @Autowired
    private PhoneNumberPoolMapper phoneNumberPoolMapper;
    
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private com.operator.mapper.PackageMapper packageMapper;

    public List<PhoneCard> getMyCards(Long userId) {
        QueryWrapper<PhoneCard> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");
        List<PhoneCard> cards = phoneCardMapper.selectList(wrapper);
        
        User user = userMapper.selectById(userId);
        // Pre-fetch packages if needed or fetch individually
        
        if (user != null) {
            for (PhoneCard card : cards) {
                if (card.getRealName() == null) {
                    card.setRealName(user.getRealName());
                }
                if (card.getIdCard() == null) {
                    card.setIdCard(user.getIdCard());
                }
                if (card.getPackageId() != null) {
                    com.operator.entity.Package pkg = packageMapper.selectById(card.getPackageId());
                    if (pkg != null) {
                        card.setPackageName(pkg.getName());
                    }
                }
            }
        }
        return cards;
    }

    public List<PhoneCard> getAllCards() {
        QueryWrapper<PhoneCard> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        List<PhoneCard> cards = phoneCardMapper.selectList(wrapper);

        for (PhoneCard card : cards) {
            User user = userMapper.selectById(card.getUserId());
            if (user != null) {
                if (card.getRealName() == null) {
                    card.setRealName(user.getRealName());
                }
                if (card.getIdCard() == null) {
                    card.setIdCard(user.getIdCard());
                }
            }
            if (card.getPackageId() != null) {
                com.operator.entity.Package pkg = packageMapper.selectById(card.getPackageId());
                if (pkg != null) {
                    card.setPackageName(pkg.getName());
                }
            }
        }
        return cards;
    }
    
    @Transactional
    public void openCard(Long userId, String phoneNumber, Long packageId, String realName, String idCard) {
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

        // Check pool
        QueryWrapper<PhoneNumberPool> poolWrapper = new QueryWrapper<>();
        poolWrapper.eq("phone_number", phoneNumber);
        PhoneNumberPool poolNumber = phoneNumberPoolMapper.selectOne(poolWrapper);
        if (poolNumber == null) {
            throw new RuntimeException("该号码不在号池中");
        }
        if (!"available".equals(poolNumber.getStatus())) {
            throw new RuntimeException("该号码已被占用");
        }
        
        // Update pool status
        poolNumber.setStatus("used");
        phoneNumberPoolMapper.updateById(poolNumber);

        QueryWrapper<PhoneCard> wrapper = new QueryWrapper<>();
        wrapper.eq("phone_number", phoneNumber);
        PhoneCard existCard = phoneCardMapper.selectOne(wrapper);
        if (existCard != null) {
            throw new RuntimeException("该手机号已被使用");
        }
        
        PhoneCard phoneCard = new PhoneCard();
        phoneCard.setUserId(userId);
        phoneCard.setPhoneNumber(phoneNumber);
        phoneCard.setStatus("正常");
        phoneCard.setPackageId(packageId);
        phoneCard.setRealName(realName);
        phoneCard.setIdCard(idCard);
        phoneCard.setCreateTime(LocalDateTime.now());
        phoneCardMapper.insert(phoneCard);
        
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderType("开卡");
        order.setPhoneCardId(phoneCard.getId());
        order.setPackageId(packageId);
        order.setStatus("待审核");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);
    }
    
    @Transactional
    public void cancelCard(Long userId, Long phoneCardId, String realName, String idCard) {
        if (!IdCardUtil.isValid(idCard)) {
            throw new RuntimeException("身份证号格式不正确");
        }

        User user = userMapper.selectById(userId);
        
        PhoneCard phoneCard = phoneCardMapper.selectById(phoneCardId);
        boolean isAdmin = user != null && "ADMIN".equalsIgnoreCase(user.getRole());
        
        if (phoneCard == null) {
            throw new RuntimeException("手机卡不存在");
        }
        
        if (!isAdmin && !phoneCard.getUserId().equals(userId)) {
            throw new RuntimeException("无权限");
        }
        
        if ("已注销".equals(phoneCard.getStatus())) {
            throw new RuntimeException("该手机卡已注销");
        }
        
        // Update status immediately
        phoneCard.setStatus("已注销");
        phoneCardMapper.updateById(phoneCard);
        
        // Return number to pool
        QueryWrapper<PhoneNumberPool> poolWrapper = new QueryWrapper<>();
        poolWrapper.eq("phone_number", phoneCard.getPhoneNumber());
        PhoneNumberPool poolNumber = phoneNumberPoolMapper.selectOne(poolWrapper);
        if (poolNumber != null) {
            poolNumber.setStatus("available");
            phoneNumberPoolMapper.updateById(poolNumber);
        }

        Order order = new Order();
        order.setUserId(phoneCard.getUserId());
        order.setOrderType("销卡");
        order.setPhoneCardId(phoneCardId);
        order.setStatus("已通过"); // Auto-approve
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);
    }
    
    @Transactional
    public void changePackage(Long userId, Long phoneCardId, Long packageId) {
        PhoneCard phoneCard = phoneCardMapper.selectById(phoneCardId);
        
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && "ADMIN".equalsIgnoreCase(user.getRole());

        if (phoneCard == null) {
            throw new RuntimeException("手机卡不存在");
        }
        
        if (!isAdmin && !phoneCard.getUserId().equals(userId)) {
            throw new RuntimeException("无权限");
        }
        
        if ("已注销".equals(phoneCard.getStatus())) {
            throw new RuntimeException("已注销的手机卡不能变更套餐");
        }
        
        Long oldPackageId = phoneCard.getPackageId();
        
        // Update package immediately
        phoneCard.setPackageId(packageId);
        phoneCardMapper.updateById(phoneCard);
        
        Order order = new Order();
        order.setUserId(phoneCard.getUserId());
        order.setOrderType("套餐变更");
        order.setPhoneCardId(phoneCardId);
        order.setPackageId(packageId);
        order.setOldPackageId(oldPackageId); // Record old package
        order.setStatus("已通过"); // Auto-approve
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);
    }
}
