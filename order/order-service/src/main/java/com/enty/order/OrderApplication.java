package com.enty.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 订单微服务入口。
 * Feign 启用与否由 config/OrderFeignConfig 按 app.mode 条件控制，
 * 本类不声明 @EnableFeignClients，避免被单体聚合扫描时产生副作用。
 */
@SpringBootApplication(scanBasePackages = "com.enty")
public class OrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }
}
