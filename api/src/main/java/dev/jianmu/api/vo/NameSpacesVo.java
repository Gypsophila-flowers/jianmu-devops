package dev.jianmu.api.vo;

import dev.jianmu.secret.aggregate.Namespace;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 命名空间列表视图对象
 * <p>
 * 属于api模块vo包，封装密钥命名空间列表和凭据管理器类型信息。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "命名空间列表VO")
public class NameSpacesVo {
    /** 凭据管理器类型 */
    private String credentialManagerType;
    /** 命名空间列表 */
    private List<Namespace> list;
}
