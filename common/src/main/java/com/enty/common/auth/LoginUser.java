package com.enty.common.auth;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 鉴权层登录用户表示，与业务模块解耦（common 不反向依赖 user-api）。
 * 网关透传、单体填充、业务读取都用它；业务代码可按需再映射成自己的模型。
 */
@Data
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String mobile;
    /** 角色/权限标识，用于接口权限校验 */
    private List<String> roles = Collections.emptyList();
}
