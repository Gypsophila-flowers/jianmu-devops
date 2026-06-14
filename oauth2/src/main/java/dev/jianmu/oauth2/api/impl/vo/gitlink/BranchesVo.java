package dev.jianmu.oauth2.api.impl.vo.gitlink;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.jianmu.oauth2.api.vo.IBranchesVo;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Gitlink平台分支信息值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现IBranchesVo接口，映射Gitlink平台返回的仓库分支列表数据结构，
 * 包含分支详情列表和响应状态信息。
 *
 * @author huangxi
 * @create 2022-07-08 16:54
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BranchesVo implements IBranchesVo {
    /**
     * 分支详情列表
     */
    private List<Branch> branches;
    /**
     * 响应状态码（1表示成功，403表示无权限）
     */
    private Integer status;
    /**
     * 响应消息
     */
    private String message;

    /**
     * 获取所有分支名称列表
     *
     * @return 分支名称列表
     */
    @Override
    public List<String> getBranchNames() {
        List<String> branchNames = new ArrayList<>();
        for (Branch branch : this.branches) {
            branchNames.add(branch.getName());
        }
        return branchNames;
    }

    /**
     * 分支详情内部类
     * <p>
     * 表示Gitlink平台单个分支的信息，包括分支名称和下载地址
     */
    @Getter
    @Setter
   public static class Branch {
        /**
         * 分支名称
         */
        private String name;
        /**
         * HTTP克隆URL
         */
        private String http_url;
        /**
         * ZIP下载URL
         */
        private String zip_url;
        /**
         * TAR下载URL
         */
        private String tar_url;
    }
}
