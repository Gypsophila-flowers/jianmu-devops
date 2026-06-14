package dev.jianmu.infrastructure.client;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.DefaultRedirectStrategy;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate 配置类
 * <p>
 * 属于 infrastructure 模块 client 子包，配置 HTTP 客户端。
 * 启用自动重定向支持，创建 RestTemplate Bean。
 * </p>
 *
 * @author Ethan Liu
 */
@Configuration
public class RestTemplateConfig {
    /**
     * 创建支持自动重定向的 RestTemplate 实例
     *
     * @return RestTemplate 实例
     */
    @Bean
    public RestTemplate restTemplate() {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        HttpClient httpClient =
                HttpClientBuilder.create()
                .setRedirectStrategy(new DefaultRedirectStrategy())
                .build();
        factory.setConnectTimeout(15000);
        factory.setReadTimeout(15000);
        factory.setHttpClient(httpClient);
        return new RestTemplate(factory);
    }
}
