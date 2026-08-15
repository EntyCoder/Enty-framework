package com.enty.order.config;

import com.enty.user.api.client.UserClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * 微服务模式下才启用 Feign：只把 UserClient 注册为 Feign 代理（本模块要调用的远程服务），
 * 不扫描本模块的 OrderClient，避免与本地实现 OrderClientImpl 冲突。
 * 单体模式下（app.mode != micro）不启用，接口由本地实现注入，调用方代码零改动。
 */
@Configuration
@EnableFeignClients(clients = UserClient.class)
@ConditionalOnProperty(name = "app.mode", havingValue = "micro", matchIfMissing = true)
public class OrderFeignConfig {
}
