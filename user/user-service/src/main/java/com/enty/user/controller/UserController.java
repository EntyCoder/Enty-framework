package com.enty.user.controller;

import com.enty.user.api.client.UserClient;
import com.enty.user.api.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户模块 REST 表现层。
 * 路径与 UserClient 契约一致（微服务模式下供 Feign 访问），业务逻辑委托给本地 UserClient 实现。
 */
@RestController
public class UserController {

    @Autowired
    private UserClient userClient;

    @GetMapping("/user/{id}")
    public UserDTO getById(@PathVariable("id") Long id) {
        return userClient.getById(id);
    }
}
