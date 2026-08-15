package com.enty.common.auth;

import org.springframework.stereotype.Service;

/**
 * 查询登录用户信息：Redis 优先，miss 再查 DB（降级），命中回写缓存。
 * 网关和单体共用。以下为示意骨架，Redis/DB 接入后按注释填充。
 */
@Service
public class UserQueryService {

    /**
     * 1. 先查 Redis：key = auth:user:{userId}，命中直接返回
     * 2. miss → 查 DB（如 user 模块的 UserClient.getById）
     * 3. DB 命中 → 回写 Redis，带过期时间（如 30 分钟）
     * 降级策略：Redis 异常时降级走 DB；DB 异常时读缓存兜底（可在此定义兜底返回值）
     */
    public LoginUser getUserWithCache(Long userId) {
        // TODO: 接入 Redis + 用户服务后实现
        // LoginUser cached = redis.get("auth:user:" + userId);
        // if (cached != null) return cached;
        //
        // LoginUser db = userClient.getById(userId);   // 或直接查库
        // if (db != null) redis.set("auth:user:" + userId, db, Duration.ofMinutes(30));
        // return db;
        return null;
    }
}
