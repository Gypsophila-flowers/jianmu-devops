package dev.jianmu.application.service;

import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.infrastructure.jgit.JgitService;
import dev.jianmu.infrastructure.mybatis.project.ProjectRepositoryImpl;
import dev.jianmu.project.aggregate.Credential;
import dev.jianmu.project.aggregate.GitRepo;
import dev.jianmu.project.repository.GitRepoRepository;
import dev.jianmu.secret.aggregate.CredentialManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Git应用服务
 * <p>
 * 属于application模块service包，负责Git仓库的克隆与同步操作。
 * 核心功能包括：Git仓库文件列表查询、项目Git仓库同步、
 * 支持SSH和HTTPS两种认证方式的仓库克隆等。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
public class GitApplication {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(GitApplication.class);

    /** 项目仓储实现 */
    private final ProjectRepositoryImpl projectRepository;
    /** Git仓库仓储 */
    private final GitRepoRepository gitRepoRepository;
    /** 密钥凭证管理器 */
    private final CredentialManager credentialManager;
    /** Spring应用事件发布器 */
    private final ApplicationEventPublisher publisher;
    /** JGit服务 */
    private final JgitService jgitService;

    public GitApplication(
            ProjectRepositoryImpl projectRepository,
            GitRepoRepository gitRepoRepository,
            CredentialManager credentialManager,
            ApplicationEventPublisher publisher,
            JgitService jgitService
    ) {
        this.projectRepository = projectRepository;
        this.gitRepoRepository = gitRepoRepository;
        this.credentialManager = credentialManager;
        this.publisher = publisher;
        this.jgitService = jgitService;
    }

    /**
     * 列出Git仓库目录下的文件
     *
     * @param dir 目录路径
     * @return 文件名与是否为目录的映射
     */
    public Map<String, Boolean> listFiles(String dir) {
        return jgitService.listFiles(dir);
    }

    /**
     * 同步项目的Git仓库
     *
     * @param projectId 项目ID
     */
    public void syncGitRepo(String projectId) {
        var project = this.projectRepository.findById(projectId)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目"));
        var gitRepo = this.gitRepoRepository.findById(project.getGitRepoId())
                .orElseThrow(() -> new DataNotFoundException("未找到Git仓库配置"));
        this.cloneGitRepo(gitRepo);
        this.publisher.publishEvent(projectId);
    }

    /**
     * 克隆Git仓库
     * <p>
     * 根据仓库凭证类型自动选择无认证、SSH密钥或HTTPS用户名密码方式克隆
     * </p>
     *
     * @param gitRepo Git仓库配置对象
     */
    public void cloneGitRepo(GitRepo gitRepo) {
        var credential = gitRepo.getCredential();
        if (null == credential.getType()) {
            this.jgitService.cloneRepo(gitRepo);
            return;
        }
        if (credential.getType().equals(Credential.Type.SSH)) {
            var key = this.credentialManager.findByNamespaceNameAndKey(credential.getNamespace(), credential.getPrivateKey())
                    .orElseThrow(() -> new DataNotFoundException("未找到密钥"));
            this.jgitService.cloneRepoWithSshKey(gitRepo, key.getKey());
            return;
        }
        if (credential.getType().equals(Credential.Type.HTTPS)) {
            var user = this.credentialManager.findByNamespaceNameAndKey(credential.getNamespace(), credential.getUserKey())
                    .orElseThrow(() -> new DataNotFoundException("未找到用户名"));
            var pass = this.credentialManager.findByNamespaceNameAndKey(credential.getNamespace(), credential.getPassKey())
                    .orElseThrow(() -> new DataNotFoundException("未找到密码"));
            this.jgitService.cloneRepoWithUserAndPass(gitRepo, user.getValue(), pass.getValue());
        }
    }
}
