package com.enty.common.auth;

import com.alibaba.ttl.TransmittableThreadLocal;

/**
 * 当前登录用户上下文。
 * 用 TransmittableThreadLocal：在线程池/异步任务里也能带上用户信息（前提是线程池用 TtlRunnable/TtlExecutors 包装）。
 * 业务代码统一通过 UserContext.get() 取当前用户，不关心用户信息是网关透传的还是单体过滤器填的。
 */
public class UserContext {

    private static final TransmittableThreadLocal<LoginUser> HOLDER = new TransmittableThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
