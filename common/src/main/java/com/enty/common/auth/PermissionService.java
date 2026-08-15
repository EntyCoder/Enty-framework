package com.enty.common.auth;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 接口权限校验。网关和单体共用。
 * TODO: 按业务实现（角色-权限表 / 注解 / 配置），当前默认放行。
 */
@Service
public class PermissionService {

    /**
     * @param path  请求路径，如 /order/{id}
     * @param roles 当前用户角色
     * @return 是否有权限访问
     */
    public boolean check(String path, List<String> roles) {
        return true;
    }
}
