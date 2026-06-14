package dev.jianmu.trigger.repository;

import dev.jianmu.trigger.aggregate.WebRequest;

import java.util.List;
import java.util.Optional;

/**
 * Webhook 请求仓储接口
 * <p>
 * 属于 trigger-core 模块，是 Webhook 请求记录的持久化仓储接口。
 * 提供 Webhook 请求记录的增删改查操作，是领域层与基础设施层之间的契约。
 * 具体实现由基础设施层提供。
 * </p>
 *
 * @author Ethan Liu
 */
public interface WebRequestRepository {
    /**
     * 添加 Webhook 请求记录
     *
     * @param webRequest 待添加的 Webhook 请求记录
     */
    void add(WebRequest webRequest);

    /**
     * 根据ID查找 Webhook 请求记录
     *
     * @param id 请求记录ID
     * @return 对应的 Webhook 请求记录，如果不存在则返回空的 Optional
     */
    Optional<WebRequest> findById(String id);

    /**
     * 更新 Webhook 请求记录
     *
     * @param webRequest 包含更新信息的 Webhook 请求记录
     */
    void update(WebRequest webRequest);

    /**
     * 根据触发器ID查找 Webhook 请求记录
     *
     * @param triggerId 触发器ID
     * @return 关联的 Webhook 请求记录，如果不存在则返回空的 Optional
     */
    Optional<WebRequest> findByTriggerId(String triggerId);

    /**
     * 根据项目ID查找最近的 Webhook 请求记录
     *
     * @param projectId 项目ID
     * @return 该项目最近的一条 Webhook 请求记录，如果不存在则返回空的 Optional
     */
    Optional<WebRequest> findLatestByProjectId(String projectId);

    /**
     * 根据项目ID查找所有 Webhook 请求记录
     *
     * @param projectId 项目ID
     * @return 该项目关联的所有 Webhook 请求记录列表
     */
    List<WebRequest> findByProjectId(String projectId);
}
