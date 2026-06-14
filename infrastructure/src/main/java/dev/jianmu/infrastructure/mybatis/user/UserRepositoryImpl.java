package dev.jianmu.infrastructure.mybatis.user;

import dev.jianmu.infrastructure.jwt.JwtProperties;
import dev.jianmu.infrastructure.mapper.user.UserMapper;
import dev.jianmu.user.aggregate.User;
import dev.jianmu.user.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.user 子包，基于 MyBatis 实现 {@link UserRepository}。
 * 提供用户的增删查功能，管理员用户通过 JWT 配置属性直接构建。
 * </p>
 *
 * @author huangxi
 */
@Repository
public class UserRepositoryImpl implements UserRepository {
    private final JwtProperties jwtProperties;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserRepositoryImpl(JwtProperties jwtProperties, UserMapper userMapper) {
        this.jwtProperties = jwtProperties;
        this.userMapper = userMapper;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * 新增项目
     * @param user
     * @return 查询结果
     */

    @Override
    public void add(User user) {
        this.userMapper.add(user);
    }

    /**
     * 新增项目
     * @param user
     * @return 查询结果
     */

    @Override
    public void update(User user) {
        this.userMapper.update(user);
    }

    /**
     * 新增项目
     * @param username
     * @return 查询结果
     */

    @Override
    public Optional<User> findByUsername(String username) {
        if (!username.equals(this.jwtProperties.getAdminUser())) {
            return Optional.empty();
        }
        return Optional.of(User.Builder.aReference()
                .username(username)
                .id("1")
                .build());
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<User> findById(String id) {
        return this.userMapper.findById(id);
    }

}
