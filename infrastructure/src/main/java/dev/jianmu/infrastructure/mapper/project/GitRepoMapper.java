package dev.jianmu.infrastructure.mapper.project;

import dev.jianmu.infrastructure.typehandler.CredentialTypeHandler;
import dev.jianmu.project.aggregate.GitRepo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

/**
 * Git 仓库 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.project 子包，提供 Git 仓库配置表的数据库操作。
 * 支持 Git 仓库的增删查，使用 CredentialTypeHandler 处理凭证字段序列化。
 * </p>
 *
 * @author Ethan Liu
 */
public interface GitRepoMapper {
    /**
     * 新增
     * @param jdbcType=BLOB
     * @param typeHandler=dev.jianmu.infrastructure.typehandler.CredentialTypeHandler}
     * @return
     */

    @Insert("insert into git_repo(id, uri, credential, branch, is_clone_all_branches, dsl_path) " +
            "values(#{id}, #{uri}, #{credential, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.CredentialTypeHandler}, #{branch}, #{isCloneAllBranches}, #{dslPath})")
    void add(GitRepo gitRepo);

    /**
     * 根据ID删除Worker
     * @param id WorkerID
     */
    @Delete("delete from git_repo where id = #{id}")
    void deleteById(String id);

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from git_repo where id = #{id}")
    @Result(column = "is_clone_all_branches", property = "isCloneAllBranches")
    @Result(column = "dsl_path", property = "dslPath")
    @Result(column = "credential", property = "credential", typeHandler = CredentialTypeHandler.class)
    Optional<GitRepo> findById(String id);
}
