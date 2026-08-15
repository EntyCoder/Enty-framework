package com.enty.common.auth;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 网关 → 业务服务之间透传用户信息的编解码。
 * 注意：Base64 只是「混淆」，不是加密，可被解码篡改。安全性依赖「业务服务只对网关/内网可见」的信任边界；
 * 若下游可能被外部直接访问，请换成 HMAC 签名或 AES 加密。
 */
public class UserTokenCoder {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private UserTokenCoder() {
    }

    /** LoginUser → Base64 字符串，注入 X-User-Info 请求头 */
    public static String encode(LoginUser user) {
        try {
            return Base64.getEncoder().encodeToString(MAPPER.writeValueAsBytes(user));
        } catch (Exception e) {
            throw new IllegalStateException("编码用户信息失败", e);
        }
    }

    /** Base64 字符串 → LoginUser */
    public static LoginUser decode(String header) {
        try {
            byte[] bytes = Base64.getDecoder().decode(header);
            return MAPPER.readValue(new String(bytes, StandardCharsets.UTF_8), LoginUser.class);
        } catch (Exception e) {
            throw new IllegalStateException("解码用户信息失败", e);
        }
    }
}
