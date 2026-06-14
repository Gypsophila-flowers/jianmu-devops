package dev.jianmu.oauth2.api.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Spring应用上下文工具类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现ApplicationContextAware接口，在Spring容器初始化时保存应用上下文引用，
 * 提供在非Spring管理的类中获取Spring Bean的静态方法。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Component
public class ApplicationContextUtils implements ApplicationContextAware {

    /**
     * Spring应用上下文实例
     */
    private static ApplicationContext applicationContext;

    /**
     * 根据Bean名称获取Spring容器中的Bean实例
     *
     * @param beanName Bean名称
     * @return 对应的Bean实例
     */
    public static Object getBean(String beanName) {
        return applicationContext.getBean(beanName);
    }

    /**
     * 根据Bean类型获取Spring容器中的Bean实例
     *
     * @param beanType Bean类型
     * @param <T>      Bean类型泛型
     * @return 对应类型的Bean实例
     */
    public static <T> T getBean(Class<T> beanType) {
        return applicationContext.getBean(beanType);
    }

    /**
     * Spring容器回调方法，保存应用上下文引用
     * <p>
     * 在非Spring管理的类中也能获取Spring中的Bean
     *
     * @param applicationContext Spring应用上下文
     * @throws BeansException 获取上下文异常时抛出
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ApplicationContextUtils.applicationContext = applicationContext;
    }
}
