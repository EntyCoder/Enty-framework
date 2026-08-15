package com.enty.order.api.client;

import com.enty.order.api.dto.OrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 订单模块跨模块契约：既是 Feign 远程接口，也是本地服务接口。
 * 双模式原理见 UserClient。
 */
@FeignClient(name = "order-service")
public interface OrderClient {

    @PostMapping("/order")
    OrderDTO create(@RequestBody OrderDTO order);

    @GetMapping("/order/{id}")
    OrderDTO getById(@PathVariable("id") Long id);

    @GetMapping("/order/{id}/buyer")
    OrderDTO getOrderWithBuyer(@PathVariable("id") Long id);
}
