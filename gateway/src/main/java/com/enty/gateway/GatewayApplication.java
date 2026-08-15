package com.enty.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 网关入口（微服务模式的统一鉴权 + 路由入口）。
 * 只扫描本模块与 common 的 auth 包：不加载 common 的 servlet 组件（GlobalExceptionHandler 等），
 * 避免 WebFlux 网关与 servlet web 冲突。
 */
@SpringBootApplication(scanBasePackages = {"com.enty.gateway", "com.enty.common.auth"})
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
