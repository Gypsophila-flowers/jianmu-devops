package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 认证信息视图对象
 * <p>
 * 属于api模块vo包，封装Worker拉取镜像所需的镜像仓库认证信息，
 * 包括仓库地址、用户名和密码。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "AuthVo")
public class Auth {
    /** 镜像仓库地址 */
    private String address;
    /** 镜像仓库用户名 */
    private String username;
    /** 镜像仓库密码 */
    private String password;
}
