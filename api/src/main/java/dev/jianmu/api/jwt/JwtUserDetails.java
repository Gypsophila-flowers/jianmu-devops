package dev.jianmu.api.jwt;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.jianmu.infrastructure.jackson2.JsonUtil;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * JWT用户详情
 * <p>
 * 属于api模块jwt包，实现Spring Security的UserDetails接口，
 * 封装JWT认证用户的详细信息，用于Spring Security认证上下文。
 * </p>
 *
 * @author Ethan Liu
 */
public class JwtUserDetails implements UserDetails {
    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    private final JwtSession jwtSession;

    @JsonIgnore
    private final String password;

    public JwtUserDetails(JwtSession jwtSession, String password) {
        this.jwtSession = jwtSession;
        this.password = password;
    }

    /**
     * 根据JWT会话信息和加密密码构建用户详情对象
     *
     * @param jwtSession         JWT会话信息
     * @param password 加密后的密码
     * @return JwtUserDetails对象
     */
    public static JwtUserDetails build(JwtSession jwtSession, String password) {
        return new JwtUserDetails(
                jwtSession,
                password
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return JsonUtil.jsonToString(jwtSession);
    }

    /**
     * 获取账户是否未过期
     *
     * @return 默认返回true
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 获取账户是否未锁定
     *
     * @return 默认返回true
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 获取凭据是否未过期
     *
     * @return 默认返回true
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 获取账户是否启用
     *
     * @return 默认返回true
     */
    @Override
    public boolean isEnabled() {
        return true;
    }

    public String getId() {
        return jwtSession.getId();
    }

}
