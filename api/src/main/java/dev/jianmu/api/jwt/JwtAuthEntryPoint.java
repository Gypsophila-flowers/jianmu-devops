package dev.jianmu.api.jwt;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JWT认证入口点
 * <p>
 * 属于api模块jwt包，处理Spring Security认证失败的请求。
 * 当未认证用户访问受保护资源时，返回401未授权响应。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthEntryPoint.class);

    /**
     * 处理认证异常，返回401未授权响应
     *
     * @param request       HTTP请求对象
     * @param response      HTTP响应对象
     * @param e 认证异常
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException, ServletException {
        logger.error("Unauthorized error: {}", e.getMessage());
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Error: Unauthorized");
    }
}
