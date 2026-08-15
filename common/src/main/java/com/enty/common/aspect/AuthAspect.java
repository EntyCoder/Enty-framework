package com.enty.common.aspect;

import com.enty.common.auth.UserContext;
import com.enty.common.auth.UserTokenCoder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 微服务模式下：解析网关透传的 X-User-Info 请求头，写入 UserContext。
 * 用 AOP 而不是拦截器，好处是按 app.mode 条件启用即可：
 * - 微服务（app.mode=micro，默认）：切面生效，每个 Controller 方法自动带用户上下文
 * - 单体（app.mode=mono）：切面不生效，用户上下文由单体过滤器直接填充，无需解析 Header
 */
@Aspect
@Component
@ConditionalOnProperty(name = "app.mode", havingValue = "micro", matchIfMissing = true)
public class AuthAspect {

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object fillUserContext(ProceedingJoinPoint pjp) throws Throwable {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String header = request.getHeader("X-User-Info");
                if (StringUtils.hasText(header)) {
                    UserContext.set(UserTokenCoder.decode(header));
                }
            }
            return pjp.proceed();
        } finally {
            // 请求结束清理，防止线程池复用串用户。
            // 若 Controller 内派发了需要上下文的异步任务，需在派发前捕获或用 TTL 包装，再考虑清理时机。
            UserContext.clear();
        }
    }
}
