package com.enty.user.api.client;

import com.enty.user.api.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户模块跨模块契约：既是 Feign 远程接口，也是本地服务接口。
 * <p>
 * 双模式关键：@FeignClient 只有在启用 @EnableFeignClients 时才会被解析成 Feign 代理；
 * 单体模式下不启用 Feign，该接口由本地业务实现（service/UserClientImpl）直接注入，调用方代码零改动。
 * </p>
 */
@FeignClient(name = "user-service")
public interface UserClient {

    @GetMapping("/user/{id}")
    UserDTO getById(@PathVariable("id") Long id);
}
