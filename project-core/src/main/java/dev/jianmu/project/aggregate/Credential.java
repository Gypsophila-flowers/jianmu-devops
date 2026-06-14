package dev.jianmu.project.aggregate;

/**
 * Git仓库认证凭据
 * <p>
 * 属于 project-core 模块，作为 GitRepo 的值对象，用于存储访问 Git 仓库所需的认证信息。
 * 支持 SSH 和 HTTPS 两种认证类型，分别对应不同的凭据字段。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-05-15 11:46
 */
public class Credential {
    /**
     * 认证类型枚举，标识Git仓库的认证方式
     */
    public enum Type {
        /** SSH密钥认证 */
        SSH,
        /** HTTPS用户名密码认证 */
        HTTPS
    }

    /** 认证类型 */
    private Type type;
    /** 凭据命名空间标识 */
    private String namespace;
    /** HTTPS认证的用户名键 */
    private String userKey;
    /** HTTPS认证的密码键 */
    private String passKey;
    /** SSH认证的私钥内容 */
    private String privateKey;

    /**
     * 获取认证类型
     *
     * @return 认证类型枚举值
     */
    public Type getType() {
        return type;
    }

    /**
     * 设置认证类型
     *
     * @param type 认证类型枚举值
     */
    public void setType(Type type) {
        this.type = type;
    }

    /**
     * 获取凭据命名空间
     *
     * @return 凭据命名空间标识
     */
    public String getNamespace() {
        return namespace;
    }

    /**
     * 设置凭据命名空间
     *
     * @param namespace 凭据命名空间标识
     */
    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    /**
     * 获取用户名键
     *
     * @return 用户名对应的键名
     */
    public String getUserKey() {
        return userKey;
    }

    /**
     * 设置用户名键
     *
     * @param userKey 用户名对应的键名
     */
    public void setUserKey(String userKey) {
        this.userKey = userKey;
    }

    /**
     * 获取密码键
     *
     * @return 密码对应的键名
     */
    public String getPassKey() {
        return passKey;
    }

    /**
     * 设置密码键
     *
     * @param passKey 密码对应的键名
     */
    public void setPassKey(String passKey) {
        this.passKey = passKey;
    }

    /**
     * 获取SSH私钥
     *
     * @return SSH私钥内容
     */
    public String getPrivateKey() {
        return privateKey;
    }

    /**
     * 设置SSH私钥
     *
     * @param privateKey SSH私钥内容
     */
    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }
}
