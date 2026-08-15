package com.enty.monolith;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * 单体模式入口。
 * 关键：不启用 @EnableFeignClients / @EnableDiscoveryClient，
 * 所有 -api 接口由各模块本地实现注入，Feign 远程调用自动变为本地方法调用，业务代码零改动。
 * 排除各 -service 的入口 Application 类，避免其 @SpringBootApplication 副作用影响单体装配。
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.enty",
        excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*\\.Application"))
public class MonolithApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonolithApplication.class, args);
    }
}
