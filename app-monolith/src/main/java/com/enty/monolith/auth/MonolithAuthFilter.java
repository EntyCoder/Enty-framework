package com.enty.monolith.auth;

import com.enty.common.auth.JwtUtil;
import com.enty.common.auth.LoginUser;
import com.enty.common.auth.PermissionService;
import com.enty.common.auth.UserContext;
import com.enty.common.auth.UserQueryService;
import io.jsonwebtoken.Claims;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 单体模式鉴权过滤器。
 * 单体没有网关，自己承担鉴权：验签 → 查用户（Redis→DB）→ 接口权限校验 → 直接填 UserContext（无需 Base64/Header 透传）。
 * 用 app.mode=mono 控制启用（与框架单开关哲学一致）：单体默认强制鉴权，
 * 未实现 UserQueryService 的取用户逻辑前，非白名单请求会返回 401。
 */
//@Component
//@ConditionalOnProperty(name = "app.mode", havingValue = "mono")
public class MonolithAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserQueryService userQuery;
    private final PermissionService permissionService;

    public MonolithAuthFilter(JwtUtil jwtUtil, UserQueryService userQuery, PermissionService permissionService) {
        this.jwtUtil = jwtUtil;
        this.userQuery = userQuery;
        this.permissionService = permissionService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            String path = request.getRequestURI();
            if (isWhitelisted(path)) {
                chain.doFilter(request, response);
                return;
            }

            // ① 取 token + 验签
            String token = parseToken(request);
            Claims claims = StringUtils.hasText(token) ? jwtUtil.verify(token) : null;
            if (claims == null) {
                writeUnauthorized(response);
                return;
            }

            // ② 查用户（Redis→DB 降级，实现见 UserQueryService）
            LoginUser user = userQuery.getUserWithCache(jwtUtil.getUserId(claims));
            if (user == null) {
                writeUnauthorized(response);
                return;
            }

            // ③ 接口权限校验
            if (!permissionService.check(path, user.getRoles())) {
                writeForbidden(response);
                return;
            }

            // ④ 直接填上下文，业务代码 UserContext.get() 取当前用户
            UserContext.set(user);
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }

    private boolean isWhitelisted(String path) {
        return path.startsWith("/auth/login") || path.startsWith("/auth/register");
    }

    private String parseToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (StringUtils.hasText(auth) && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return request.getParameter("token");
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"未授权\"}");
    }

    private void writeForbidden(HttpServletResponse response) throws IOException {
        response.setStatus(403);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"message\":\"无权限\"}");
    }
}
