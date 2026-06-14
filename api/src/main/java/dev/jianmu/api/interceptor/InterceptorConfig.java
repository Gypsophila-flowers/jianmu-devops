package dev.jianmu.api.interceptor;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 拦截器配置类
 * <p>
 * 属于api模块interceptor包，配置Worker认证拦截器，
 * 将WorkerInterceptor注册到所有/workers/**路径。
 * </p>
 *
 * @author Daihw
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {
    /** Worker拦截器 */
    private final WorkerInterceptor workerInterceptor;

    public InterceptorConfig(WorkerInterceptor workerInterceptor) {
        this.workerInterceptor = workerInterceptor;
    }

    /**
     * 注册Worker认证拦截器到/workers/**路径
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this.workerInterceptor).addPathPatterns("/workers/**");
    }
}
