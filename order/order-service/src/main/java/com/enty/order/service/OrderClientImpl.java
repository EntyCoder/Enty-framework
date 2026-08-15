package com.enty.order.service;

import com.enty.order.api.client.OrderClient;
import com.enty.order.api.dto.OrderDTO;
import com.enty.user.api.client.UserClient;
import com.enty.user.api.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/**
 * OrderClient 的业务实现。
 * userClient 是跨模块调用点：微服务模式下为 Feign 代理（走 HTTP + Nacos），
 * 单体模式下自动注入本进程内的本地 Bean，调用方代码一致。
 */
@Service
public class OrderClientImpl implements OrderClient {

    private static final AtomicLong ID_GEN = new AtomicLong(1000);

    @Autowired
    private UserClient userClient;

    @Override
    public OrderDTO create(OrderDTO order) {
        if (order.getId() == null) {
            order.setId(ID_GEN.incrementAndGet());
        }
        if (order.getOrderNo() == null) {
            order.setOrderNo("ORD-" + order.getId());
        }
        return order;
    }

    @Override
    public OrderDTO getById(Long id) {
        OrderDTO order = new OrderDTO();
        order.setId(id);
        order.setOrderNo("ORD-" + id);
        order.setUserId(1L);
        order.setAmount(new BigDecimal("100.00"));
        return order;
    }

    @Override
    public OrderDTO getOrderWithBuyer(Long id) {
        OrderDTO order = getById(id);
        UserDTO buyer = userClient.getById(order.getUserId());
        order.setBuyerName(buyer.getName());
        return order;
    }
}
