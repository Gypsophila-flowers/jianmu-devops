package dev.jianmu.api.jwt;

import dev.jianmu.infrastructure.jackson2.JsonUtil;
import dev.jianmu.infrastructure.jwt.JwtProperties;
import dev.jianmu.oauth2.api.config.OAuth2Properties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT认证令牌过滤器
 * <p>
 * 属于api模块jwt包，继承OncePerRequestFilter，在每次请求中解析JWT令牌
 * 并设置Spring Security认证上下文。从请求头Authorization中提取Bearer令牌，
 * 验证后构建认证信息放入SecurityContext。
 * </p>
 *
 * @author Ethan Liu
 */
public class JwtAuthTokenFilter extends OncePerRequestFilter {
    /** JWT令牌提供者 */
    private final JwtProvider jwtProvider;
    private final OAuth2Properties oAuth2Properties;
    private final JwtProperties jwtProperties;

    public JwtAuthTokenFilter(JwtProvider jwtProvider, OAuth2Properties oAuth2Properties, JwtProperties jwtProperties) {
        this.jwtProvider = jwtProvider;
        this.oAuth2Properties = oAuth2Properties;
        this.jwtProperties = jwtProperties;
    }

    /**
     * 执行JWT令牌过滤逻辑，解析令牌并设置认证上下文
     *
     * @param request     HTTP请求对象
     * @param response    HTTP响应对象
     * @param filterChain 过滤器链
     * @throws ServletException Servlet异常
     * @throws IOException      IO异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = parseJwt(request);
            if (jwt != null && this.jwtProvider.validateJwtToken(jwt)) {
                String jwtSession = this.jwtProvider.getUsernameFromToken(jwt);
                JwtUserDetails userDetails = new JwtUserDetails(JsonUtil.stringToJson(jwtSession, JwtSession.class),
                        this.jwtProperties.getEncryptedPassword(this.oAuth2Properties.getClientSecret()));
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                String newJwt = this.jwtProvider.generateJwtToken(authentication);
                response.setHeader("X-Authorization-Token", newJwt);
            }
        } catch (RuntimeException e) {
            logger.error("Cannot set user authentication: {}", e);
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 从HTTP请求头中解析JWT令牌
     *
     * @param request HTTP请求对象
     * @return JWT令牌字符串，若不存在则返回null
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7, headerAuth.length());
        }

        return null;
    }
}
