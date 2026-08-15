package com.enty.user.service;

import com.enty.user.api.client.UserClient;
import com.enty.user.api.dto.UserDTO;
import org.springframework.stereotype.Service;

/**
 * UserClient 的业务实现。
 * 单体模式下被 @Autowired 直接注入；微服务模式下由 Controller 本地委托，供远程 Feign 调用。
 */
@Service
public class UserClientImpl implements UserClient {

    @Override
    public UserDTO getById(Long id) {
        UserDTO user = new UserDTO();
        user.setId(id);
        user.setName("用户" + id);
        user.setMobile("1380000" + id);
        return user;
    }
}
