package com.enty.order.controller;

import com.enty.order.api.client.OrderClient;
import com.enty.order.api.dto.OrderDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单模块 REST 表现层。
 * 路径与 OrderClient 契约一致（微服务模式下供 Feign 访问），业务逻辑委托给本地 OrderClient 实现。
 */
@RestController
public class OrderController {

    @Autowired
    private OrderClient orderClient;

    @PostMapping("/order")
    public OrderDTO create(@RequestBody OrderDTO order) {
        return orderClient.create(order);
    }

    @GetMapping("/order/{id}")
    public OrderDTO getById(@PathVariable("id") Long id) {
        return orderClient.getById(id);
    }

    @GetMapping("/order/{id}/buyer")
    public OrderDTO getOrderWithBuyer(@PathVariable("id") Long id) {
        return orderClient.getOrderWithBuyer(id);
    }
}
