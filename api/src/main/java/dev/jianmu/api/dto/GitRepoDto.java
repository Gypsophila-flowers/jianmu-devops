package dev.jianmu.api.dto;

import dev.jianmu.project.aggregate.Credential;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Git仓库数据传输对象
 * <p>
 * 属于api模块dto包，用于克隆Git仓库或导入DSL时传递仓库信息。
 * 包含仓库URI、认证凭据、分支、DSL路径和项目组ID。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "GitRepoDto")
public class GitRepoDto {
    /** Git仓库ID */
    @NotBlank(message = "参数id不能为空", groups = AddGroup.class)
    private String id;
    /** Git仓库URI地址 */
    @Schema(required = true)
    @NotBlank(message = "参数Uri不能为空")
    private String uri;
    /** Git仓库认证凭据 */
    @Schema(required = true)
    @NotNull(message = "参数credential不能为空")
    private Credential credential;
    /** Git仓库分支 */
    @Schema(required = true)
    @NotBlank(message = "参数Branch不能为空")
    private String branch;
    /** DSL文件路径 */
    @NotBlank(message = "参数dslPath不能为空", groups = AddGroup.class)
    private String dslPath;
    /** 项目组ID */
    @NotBlank(message = "项目组ID不能为空")
    @Schema(description = "项目组ID")
    private String projectGroupId;
}
