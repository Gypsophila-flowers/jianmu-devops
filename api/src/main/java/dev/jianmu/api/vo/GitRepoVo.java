package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Git仓库视图对象
 * <p>
 * 属于api模块vo包，封装Git仓库的基本信息，包括ID、URI和分支。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Git仓库Vo")
public class GitRepoVo {
    /** Git仓库ID */
    private String id;
    /** Git仓库URI */
    private String uri;
    /** Git仓库分支 */
    private String branch;
}
