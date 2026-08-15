package com.enty.gateway.filter;

import com.enty.common.auth.JwtUtil;
import com.enty.common.auth.LoginUser;
import com.enty.common.auth.PermissionService;
import com.enty.common.auth.UserQueryService;
import com.enty.common.auth.UserTokenCoder;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关统一鉴权：验签 → 查用户（Redis→DB 降级）→ 接口权限校验 → Base64 注入 Header 透传下游。
 * 微服务模式下所有业务请求都走这里鉴权。
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;
    private final UserQueryService userQuery;
    private final PermissionService permissionService;

    public AuthGlobalFilter(JwtUtil jwtUtil, UserQueryService userQuery, PermissionService permissionService) {
        this.jwtUtil = jwtUtil;
        this.userQuery = userQuery;
        this.permissionService = permissionService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }

        // ① 取 token（Authorization: Bearer xxx，或 query 参数 token）
        String token = parseToken(exchange);
        if (!StringUtils.hasText(token)) {
            return unauthorized(exchange);
        }

        // ② 验签
        io.jsonwebtoken.Claims claims = jwtUtil.verify(token);
        if (claims == null) {
            return unauthorized(exchange);
        }
        Long userId = jwtUtil.getUserId(claims);

        // ③ 查用户信息：Redis → DB 降级（实现见 UserQueryService）
        LoginUser user = userQuery.getUserWithCache(userId);
        if (user == null) {
            return unauthorized(exchange);
        }

        // ④ 接口权限校验
        if (!permissionService.check(path, user.getRoles())) {
            return forbidden(exchange);
        }

        // ⑤ 用户信息 Base64 编码后注入 Header，透传给下游业务服务
        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .header("X-User-Info", UserTokenCoder.encode(user))
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private boolean isWhitelisted(String path) {
        return path.startsWith("/auth/login") || path.startsWith("/auth/register");
    }

    private String parseToken(ServerWebExchange exchange) {
        String auth = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (StringUtils.hasText(auth) && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return exchange.getRequest().getQueryParams().getFirst("token");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    private Mono<Void> forbidden(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -100; // 网关过滤器中最优先执行
    }
}
