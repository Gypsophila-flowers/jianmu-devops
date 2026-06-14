package dev.jianmu.api.jwt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.infrastructure.jwt.JwtProperties;
import dev.jianmu.oauth2.api.exception.JsonParseException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * 用户上下文持有者
 * <p>
 * 属于api模块jwt包，提供从当前HTTP请求中提取JWT令牌并解析为用户会话信息的能力。
 * 通过请求上下文获取Authorization头中的JWT令牌，解析后返回JwtSession对象。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
public class UserContextHolder {
    /** JSON对象映射器 */
    private final static ObjectMapper mapper = new ObjectMapper();

    /** JWT配置属性 */
    private final JwtProperties jwtProperties;

    public UserContextHolder(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /**
     * 获取当前请求的用户会话信息
     * <p>
     * 从HTTP请求头中提取JWT令牌，解析其中的Subject获取用户会话。
     * </p>
     *
     * @return 当前用户的JWT会话信息
     * @throws JsonParseException JSON解析异常
     */
    public JwtSession getSession() {
        String jwt = (((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes()))
                .getRequest())
                .getHeader("Authorization")
                .substring(7);
        String userJson = Jwts.parserBuilder()
                .setSigningKey(this.jwtProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8))
                .build()
                .parseClaimsJws(jwt)
                .getBody()
                .getSubject();
        try {
            return mapper.readValue(userJson, JwtSession.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }
    }
}

