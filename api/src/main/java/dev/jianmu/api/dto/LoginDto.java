package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录数据传输对象
 * <p>
 * 属于api模块dto包，用于用户名密码方式登录时传递认证信息。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "LoginDto")
public class LoginDto {
    /** 用户名 */
    @Schema(required = true)
    @NotBlank(message = "username不能为空")
    private String username;

    /** 密码 */
    @Schema(required = true)
    @NotBlank(message = "password不能为空")
    private String password;
}
