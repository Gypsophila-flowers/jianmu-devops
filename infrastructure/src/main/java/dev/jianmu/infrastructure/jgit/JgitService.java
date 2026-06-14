package dev.jianmu.infrastructure.jgit;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import dev.jianmu.project.aggregate.GitRepo;
import org.apache.commons.io.IOUtils;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.JschConfigSessionFactory;
import org.eclipse.jgit.transport.OpenSshConfig;
import org.eclipse.jgit.transport.SshTransport;
import org.eclipse.jgit.transport.TransportHttp;
import org.eclipse.jgit.util.FS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * JGit 服务
 * <p>
 * 属于 infrastructure 模块 jgit 子包，基于 JGit 实现 Git 仓库操作。
 * 支持 HTTPS 和 SSH 两种克隆方式，提供克隆仓库和读取 .gitignore 文件功能。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
public class JgitService {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(JgitService.class);
    /** 临时目录路径前缀 */
    private static final String TMPDIR = "/tmp/";

    /**
     * 列出目录下的文件和子目录
     *
     * @param directory 目录对象
     * @return 文件名到是否为目录的映射
     */
    private Map<String, Boolean> listFile(File directory) {
        var files = directory.listFiles();
        if (files != null) {
            return Arrays.stream(files)
                    .map(file -> Map.entry(file.getName(), file.isDirectory()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        } else {
            return Map.of();
        }
    }

    /**
     * 递归删除目录及其内容
     *
     * @param dir 待删除的目录
     * @return 删除成功返回 true
     */
    private boolean deleteDir(File dir) {
        if (dir.isDirectory()) {
            String[] children = dir.list();
            if (children == null) {
                return false;
            }
            for (String child : children) {
                boolean success = deleteDir(new File(dir, child));
                if (!success) {
                    return false;
                }
            }
        }
        return dir.delete();
    }

    /**
     * 清理指定 Git 仓库的本地缓存目录
     *
     * @param gitRepoId Git 仓库ID
     */
    public void cleanUp(String gitRepoId) {
        File directory = new File("/tmp/" + gitRepoId);
        var res = this.deleteDir(directory);
        logger.info("Git缓存文件清除结果为: {}", res);
    }

    /**
     * 从本地缓存的 Git 仓库中读取 DSL 文件内容
     *
     * @param gitRepoId Git 仓库ID
     * @param dslPath   DSL 文件相对路径
     * @return DSL 文件文本内容
     * @throws RuntimeException 读取失败时抛出
     */
    public String readDsl(String gitRepoId, String dslPath) {
        try (FileReader fileReader = new FileReader("/tmp/" + gitRepoId + "/" + dslPath, StandardCharsets.UTF_8)) {
            String dslText = IOUtils.toString(fileReader);
            fileReader.close();
            return dslText;
        } catch (IOException e) {
            logger.error("读取DSL异常：", e);
            throw new RuntimeException("读取DSL异常");
        }
    }

    /**
     * 列出指定 Git 仓库本地缓存目录下的文件和子目录
     *
     * @param dir 目录路径（相对于 /tmp/）
     * @return 文件名到是否为目录的映射
     */
    public Map<String, Boolean> listFiles(String dir) {
        File directory = new File("/tmp/" + dir);
        return this.listFile(directory);
    }

    /**
     * 使用用户名和密码通过 HTTPS 克隆 Git 仓库
     *
     * @param gitRepo Git 仓库配置信息
     * @param user    用户名
     * @param pass    密码
     * @throws RuntimeException 克隆失败时抛出
     */
    public void cloneRepoWithUserAndPass(GitRepo gitRepo, String user, String pass) {
        this.cleanUp(gitRepo.getId());
        File directory = new File(TMPDIR + gitRepo.getId());
        try (
                Git newlyCloned = Git.cloneRepository()
                        .setDirectory(directory)
                        .setURI(gitRepo.getUri())
                        .setBranch(gitRepo.getBranch())
                        .setTransportConfigCallback(transport -> {
                            if (transport instanceof TransportHttp) {
                                ((TransportHttp) transport).setPreemptiveBasicAuthentication(user, pass);
                            }
                        }).call()
        ) {
            logger.info("Clone Git Repo: {} 成功", gitRepo.getUri());
        } catch (GitAPIException e) {
            logger.error("Clone Failed:", e);
            this.cleanUp(gitRepo.getId());
            throw new RuntimeException("克隆失败");
        }
    }


    /**
     * 使用 SSH 密钥克隆 Git 仓库
     *
     * @param gitRepo Git 仓库配置信息
     * @param sshKey  SSH 私钥内容
     * @throws RuntimeException 克隆失败时抛出
     */
    public void cloneRepoWithSshKey(GitRepo gitRepo, String sshKey) {
        this.cleanUp(gitRepo.getId());
        File directory = new File(TMPDIR + gitRepo.getId());
        try (
                Git newlyCloned = Git.cloneRepository()
                        .setDirectory(directory)
                        .setURI(gitRepo.getUri())
                        .setBranch(gitRepo.getBranch())
                        .setTransportConfigCallback(transport -> {
                            if (transport instanceof SshTransport) {
                                ((SshTransport) transport).setSshSessionFactory(new JschConfigSessionFactory() {
                                    @Override
                                    protected void configure(OpenSshConfig.Host hc, Session session) {
                                        session.setConfig("StrictHostKeyChecking", "no");
                                    }

                                    @Override
                                    protected JSch createDefaultJSch(FS fs) throws JSchException {
                                        JSch sch = super.createDefaultJSch(fs);
                                        byte[] prvKey = sshKey.getBytes(StandardCharsets.UTF_8);
                                        sch.addIdentity("gitKey", prvKey, null, null);
                                        return sch;
                                    }
                                });
                            }
                        }).call()
        ) {
            logger.info("Clone Git Repo: {} 成功", gitRepo.getUri());
        } catch (GitAPIException e) {
            logger.error("Clone Failed:", e);
            this.cleanUp(gitRepo.getId());
            throw new RuntimeException("克隆失败");
        }
    }

    /**
     * 克隆 Git 仓库到本地临时目录
     *
     * @param gitRepo Git 仓库配置信息
     * @throws RuntimeException 克隆失败时抛出
     */
    public void cloneRepo(GitRepo gitRepo) {
        this.cleanUp(gitRepo.getId());
        File directory = new File(TMPDIR + gitRepo.getId());
        try (
                Git newlyCloned = Git.cloneRepository()
                        .setDirectory(directory)
                        .setURI(gitRepo.getUri())
                        .setBranch(gitRepo.getBranch())
                        .setTransportConfigCallback(transport -> {
                            if (transport instanceof SshTransport) {
                                ((SshTransport) transport).setSshSessionFactory(new JschConfigSessionFactory() {
                                    @Override
                                    protected void configure(OpenSshConfig.Host hc, Session session) {
                                        session.setConfig("StrictHostKeyChecking", "no");
                                    }
                                });
                            }
                        }).call()
        ) {
            logger.info("Clone Git Repo: {} 成功", gitRepo.getUri());
        } catch (GitAPIException e) {
            logger.error("Clone Failed:", e);
            this.cleanUp(gitRepo.getId());
            throw new RuntimeException("克隆失败");
        }
    }
}
