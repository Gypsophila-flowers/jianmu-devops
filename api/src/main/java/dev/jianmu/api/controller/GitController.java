package dev.jianmu.api.controller;

import dev.jianmu.api.dto.GitRepoDto;
import dev.jianmu.api.mapper.GitRepoMapper;
import dev.jianmu.api.vo.GitRepoVo;
import dev.jianmu.application.service.GitApplication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Git仓库控制器
 * <p>
 * 属于api模块controller包，提供Git仓库的文件列表查询和仓库克隆功能。
 * 支持通过HTTPS或SSH方式克隆Git仓库，并返回仓库文件结构。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("git")
@Tag(name = "Git", description = "Git API")
@SecurityRequirement(name = "bearerAuth")
public class GitController {
    /** Git应用服务 */
    private final GitApplication gitApplication;

    public GitController(GitApplication gitApplication) {
        this.gitApplication = gitApplication;
    }

    /**
     * 查询Git仓库指定目录下的文件列表
     *
     * @param dir 目录路径
     * @return 文件名与是否为目录的映射，true为目录，false为文件
     */
    @GetMapping("/list")
    @Operation(summary = "返回文件列表", description = "返回文件列表，true为目录，false为文件")
    public Map<String, Boolean> listFiles(@RequestParam("dir") String dir) {
        return this.gitApplication.listFiles(dir);
    }

    /**
     * 克隆Git仓库
     *
     * @param gitRepoDto Git仓库DTO
     * @return Git仓库视图对象
     */
    @PostMapping("/clone")
    @Operation(summary = "克隆Git库", description = "克隆Git库并返回文件Map，当使用SSH克隆时必须提供key")
    public GitRepoVo cloneGitRepo(@RequestBody @Valid GitRepoDto gitRepoDto) {
        var gitRepo = GitRepoMapper.INSTANCE.toGitRepoWithoutId(gitRepoDto);
        this.gitApplication.cloneGitRepo(gitRepo);
        return GitRepoMapper.INSTANCE.toGitRepoVo(gitRepo);
    }
}
