package dev.jianmu.user.aggregate;

/**
 * 用户聚合根
 * <p>
 * 所属模块：user-core
 * <p>
 * 表示系统中的用户实体，包含第三方平台用户ID、头像、昵称、扩展数据及用户名等信息。
 * 提供建造者模式（Builder）以支持灵活的对象构建。
 *
 * @author huangxi
 * @create 2022-06-29 15:51
 */
public class User {
    /**
     * 第三方平台用户id
     */
    private String id;

    /**
     * 头像
     */
    private String avatarUrl;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 数据
     */
    private String data;

    /**
     * 用户名
     */
    private String username;

    /**
     * 默认无参构造函数
     */
    public User() {
    }


    /**
     * 全参构造函数
     *
     * @param id        第三方平台用户ID
     * @param avatarUrl 头像地址
     * @param nickname  昵称
     * @param data      扩展数据
     * @param username  用户名
     */
    public User(String id, String avatarUrl, String nickname, String data, String username) {
        this.id = id;
        this.avatarUrl = avatarUrl;
        this.nickname = nickname;
        this.data = data;
        this.username = username;
    }

    /**
     * 获取第三方平台用户ID
     *
     * @return 第三方平台用户ID
     */
    public String getId() {
        return id;
    }

    /**
     * 设置第三方平台用户ID
     *
     * @param id 第三方平台用户ID
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取头像地址
     *
     * @return 头像地址
     */
    public String getAvatarUrl() {
        return avatarUrl;
    }

    /**
     * 设置头像地址
     *
     * @param avatarUrl 头像地址
     */
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    /**
     * 获取昵称
     *
     * @return 昵称
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * 设置昵称
     *
     * @param nickname 昵称
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * 获取扩展数据
     *
     * @return 扩展数据
     */
    public String getData() {
        return data;
    }

    /**
     * 设置扩展数据
     *
     * @param data 扩展数据
     */
    public void setData(String data) {
        this.data = data;
    }

    /**
     * 获取用户名
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置用户名
     *
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 用户建造者
     * <p>
     * 提供建造者模式以灵活构建 User 实例，支持链式调用设置各属性。
     */
    public static class Builder {
        /**
         * 第三方平台用户id
         */
        private String id;
        /**
         * 头像
         */
        private String avatarUrl;
        /**
         * 昵称
         */
        private String nickname;
        /**
         * 数据
         */
        private String data;
        /**
         * 用户名
         */
        private String username;

        /**
         * 默认构造函数
         */
        public Builder() {
        }

        /**
         * 创建一个新的 Builder 实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aReference() {
            return new Builder();
        }

        /**
         * 设置第三方平台用户ID
         *
         * @param id 第三方平台用户ID
         * @return 当前 Builder 实例，支持链式调用
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * 设置头像地址
         *
         * @param avatarUrl 头像地址
         * @return 当前 Builder 实例，支持链式调用
         */
        public Builder avatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
            return this;
        }

        /**
         * 设置昵称
         *
         * @param nickname 昵称
         * @return 当前 Builder 实例，支持链式调用
         */
        public Builder nickname(String nickname) {
            this.nickname = nickname;
            return this;
        }

        /**
         * 设置扩展数据
         *
         * @param data 扩展数据
         * @return 当前 Builder 实例，支持链式调用
         */
        public Builder data(String data) {
            this.data = data;
            return this;
        }

        /**
         * 设置用户名
         *
         * @param username 用户名
         * @return 当前 Builder 实例，支持链式调用
         */
        public Builder username(String username) {
            this.username = username;
            return this;
        }

        /**
         * 构建 User 实例
         *
         * @return 构建完成的用户聚合根实例
         */
        public User build() {
            var user = new User();
            user.id = this.id;
            user.avatarUrl = this.avatarUrl;
            user.nickname = this.nickname;
            user.data = this.data;
            user.username = this.username;
            return user;
        }
    }
}
