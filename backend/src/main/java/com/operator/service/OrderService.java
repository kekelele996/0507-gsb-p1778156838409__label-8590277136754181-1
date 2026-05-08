package com.operator.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.operator.entity.Order;
import com.operator.entity.PhoneCard;
import com.operator.mapper.OrderMapper;
import com.operator.mapper.PhoneCardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private PhoneCardMapper phoneCardMapper;
    
    public List<Order> getUserOrders(Long userId) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");
        return orderMapper.selectList(wrapper);
    }
    
    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        if ("已通过".equals(status)) {
            if ("开卡".equals(order.getOrderType())) {
                PhoneCard phoneCard = phoneCardMapper.selectById(order.getPhoneCardId());
                if (phoneCard != null) {
                    phoneCard.setStatus("正常");
                    phoneCard.setPackageId(order.getPackageId());
                    phoneCardMapper.updateById(phoneCard);
                }
            } else if ("销卡".equals(order.getOrderType())) {
                PhoneCard phoneCard = phoneCardMapper.selectById(order.getPhoneCardId());
                if (phoneCard != null) {
                    phoneCard.setStatus("已注销");
                    phoneCardMapper.updateById(phoneCard);
                }
            } else if ("套餐变更".equals(order.getOrderType())) {
                PhoneCard phoneCard = phoneCardMapper.selectById(order.getPhoneCardId());
                if (phoneCard != null) {
                    phoneCard.setPackageId(order.getPackageId());
                    phoneCardMapper.updateById(phoneCard);
                }
            }
        }
    }
}
