package dev.jianmu.api.controller;

import dev.jianmu.api.dto.JwtResponse;
import dev.jianmu.api.dto.LoginDto;
import dev.jianmu.api.jwt.JwtProvider;
import dev.jianmu.api.jwt.JwtSession;
import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.application.exception.NotAllowAuthSignInException;
import dev.jianmu.infrastructure.jackson2.JsonUtil;
import dev.jianmu.infrastructure.jwt.JwtProperties;
import dev.jianmu.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 * <p>
 * 属于api模块controller包，提供基于用户名密码的传统登录认证功能。
 * 通过Spring Security认证后生成JWT令牌返回给客户端。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("auth")
@Tag(name = "Auth", description = "Auth API")
public class AuthController {
    /** Spring Security认证提供者 */
    private final AuthenticationProvider authenticationProvider;
    /** JWT令牌提供者 */
    private final JwtProvider jwtProvider;
    /** 用户仓库 */
    private final UserRepository userRepository;
    /** JWT配置属性 */
    private final JwtProperties jwtProperties;

    public AuthController(AuthenticationProvider authenticationProvider, JwtProvider jwtProvider, UserRepository userRepository, JwtProperties jwtProperties) {
        this.authenticationProvider = authenticationProvider;
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
        this.jwtProperties = jwtProperties;
    }

    /**
     * 用户名密码登录认证
     *
     * @param loginDto 登录参数DTO
     * @return JWT响应对象，包含令牌和用户信息
     */
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginDto loginDto) {
        this.beforeAuthenticate();
        var user = this.userRepository.findByUsername(loginDto.getUsername())
                .orElseThrow(() -> new DataNotFoundException("未找到该用户名"));

        Authentication authentication = this.authenticationProvider.authenticate(
                new UsernamePasswordAuthenticationToken(JsonUtil.jsonToString(JwtSession.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .build()), loginDto.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtProvider.generateJwtToken(authentication);

        return ResponseEntity.ok(JwtResponse.builder()
                .token(jwt)
                .id(user.getId())
                .username(user.getUsername())
                .type("Bearer")
                .build());
    }

    /**
     * 登录前校验，检查是否允许用户名密码方式登录
     */
    private void beforeAuthenticate() {
        if (!this.jwtProperties.checkAdminPassword()) {
            throw new NotAllowAuthSignInException("不允许使用用户名密码的方式登录，请与管理员联系");
        }
    }
}
