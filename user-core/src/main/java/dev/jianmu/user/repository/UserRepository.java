package dev.jianmu.user.repository;

import dev.jianmu.user.aggregate.User;

import java.util.Optional;

/**
 * 用户仓储接口
 * <p>
 * 所属模块：user-core
 * <p>
 * 定义用户聚合根的持久化操作，包括新增、更新以及按用户名和ID查询等功能。
 *
 * @author Ethan Liu
 * @create 2021-05-17 21:59
 */
public interface UserRepository {

    /**
     * 新增用户
     *
     * @param user 待新增的用户聚合根，不可为 null
     */
    void add(User user);

    /**
     * 更新用户信息
     *
     * @param user 包含更新内容的用户聚合根，不可为 null
     */
    void update(User user);

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名，不可为 null
     * @return 包含匹配用户的 Optional，若未找到则为空 Optional
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据用户ID查找用户
     *
     * @param id 用户ID，不可为 null
     * @return 包含匹配用户的 Optional，若未找到则为空 Optional
     */
    Optional<User> findById(String id);
}
