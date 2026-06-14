package dev.jianmu.api.interceptor;

import dev.jianmu.infrastructure.GlobalProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Worker认证拦截器
 * <p>
 * 属于api模块interceptor包，拦截Worker API请求，验证X-Jianmu-Token请求头
 * 是否与配置的Worker密钥匹配，不匹配则返回403禁止访问。
 * </p>
 *
 * @author Daihw
 */
@Component
public class WorkerInterceptor implements HandlerInterceptor {
    /** 全局配置属性 */
    private final GlobalProperties globalProperties;

    public WorkerInterceptor(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    /**
     * 请求预处理，验证Worker Token
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  处理器对象
     * @return Token验证通过返回true，否则返回false并设置403状态码
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("X-Jianmu-Token");
        if (StringUtils.hasText(token) && token.equals(this.globalProperties.getWorker().getSecret())) {
            return true;
        }
        response.setStatus(HttpStatus.SC_FORBIDDEN);
        return false;
    }
}
