package com.enty.common.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 双模式唯一开关：读取 app.mode，mono=单体时自动关闭 Nacos 服务发现/注册。
 * 配合 OrderFeignConfig（Feign 开关），让 app.mode 一个属性同时控制 Feign 与 Nacos discovery，
 * 业务模块无需在 yml 里分别手写 discovery 开关。
 * 执行顺序需晚于 ConfigDataEnvironmentPostProcessor（HIGHEST_PRECEDENCE+10），保证 application.yml 已加载。
 */
public class AppModeEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String mode = environment.getProperty("app.mode");
        if ("mono".equalsIgnoreCase(mode)) {
            Map<String, Object> overrides = new LinkedHashMap<>();
            overrides.put("spring.cloud.nacos.discovery.enabled", "false");
            overrides.put("spring.cloud.discovery.enabled", "false");
            environment.getPropertySources()
                    .addFirst(new MapPropertySource("mono-mode-discovery-disabled", overrides));
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 100;
    }
}
