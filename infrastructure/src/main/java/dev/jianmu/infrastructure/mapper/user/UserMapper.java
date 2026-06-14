package dev.jianmu.infrastructure.mapper.user;

import dev.jianmu.user.aggregate.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Optional;

/**
 * 用户 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.user 子包，提供用户表的数据库操作。
 * 支持用户的增删改查。
 * </p>
 *
 * @author huangxi
 */
public interface UserMapper {
    /**
     * 根据ID查找用户
     *
     * @param id 用户ID
     * @return 用户对象
     */
    @Select("SELECT * FROM `user` WHERE id = #{id}")
    @Result(column = "id", property = "id")
    @Result(column = "avatar_url", property = "avatarUrl")
    @Result(column = "nickname", property = "nickname")
    @Result(column = "data", property = "data")
    @Result(column = "username", property = "username")
    Optional<User> findById(String id);

    /**
     * 新增用户
     *
     * @param user 用户对象
     */
    @Insert("insert into user(id, avatar_url, nickname, data, username) " +
            "values(#{id}, #{avatarUrl}, #{nickname}, #{data}, #{username})")
    void add(User user);

    /**
     * 更新用户信息
     *
     * @param user 用户对象
     */
    @Update("update user set avatar_url = #{avatarUrl}, nickname = #{nickname}, data = #{data}, username = #{username} where id = #{id}")
    void update(User user);
}
