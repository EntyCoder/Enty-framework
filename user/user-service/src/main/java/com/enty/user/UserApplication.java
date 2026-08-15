package com.enty.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 用户微服务入口。
 * scanBasePackages 覆盖 com.enty 下的 common 通用组件；Feign 启用与否由各 config 按 app.mode 控制，
 * 本类不声明 @EnableFeignClients，避免被单体聚合扫描时产生副作用。
 */
@SpringBootApplication(scanBasePackages = "com.enty")
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
