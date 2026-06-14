package dev.jianmu.api.jwt;

import dev.jianmu.infrastructure.jackson2.JsonUtil;
import dev.jianmu.infrastructure.jwt.JwtProperties;
import dev.jianmu.oauth2.api.config.OAuth2Properties;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * JWT用户详情服务
 * <p>
 * 属于api模块jwt包，实现Spring Security的UserDetailsService接口。
 * 从JWT会话JSON字符串中解析用户信息，构建Spring Security可识别的UserDetails对象。
 * </p>
 *
 * @author huangxi
 */
@Service
public class JwtUserDetailsService implements UserDetailsService {
    /** OAuth2配置属性 */
    private final OAuth2Properties oAuth2Properties;
    /** JWT配置属性 */
    private final JwtProperties jwtProperties;

    public JwtUserDetailsService(OAuth2Properties oAuth2Properties, JwtProperties jwtProperties) {
        this.oAuth2Properties = oAuth2Properties;
        this.jwtProperties = jwtProperties;
    }

    /**
     * 根据JWT会话JSON字符串加载用户详情
     *
     * @param jwtSession JWT会话JSON字符串
     * @return Spring Security用户详情对象
     * @throws UsernameNotFoundException 用户未找到异常
     */
    @Override
    public UserDetails loadUserByUsername(String jwtSession) throws UsernameNotFoundException {
        JwtSession session = JsonUtil.stringToJson(jwtSession, JwtSession.class);
        return JwtUserDetails.build(session, this.jwtProperties.getEncryptedPassword(this.oAuth2Properties.getClientSecret()));
    }
}
