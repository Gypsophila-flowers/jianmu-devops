package dev.jianmu.task.repository;

import dev.jianmu.task.aggregate.Volume;

import java.util.List;
import java.util.Optional;

/**
 * 存储卷仓储接口，属于 task-core 模块。
 * <p>
 * 定义存储卷（Volume）的持久化操作契约，包括存储卷的创建、查询、
 * 激活、标记污染、清理和删除等操作。基础设施层需提供具体实现，
 * 负责与数据库或其他持久化存储进行交互。
 * </p>
 *
 * @author <a href="https://gitee.com/ethan-liu">Ethan Liu</a>
 */
public interface VolumeRepository {
    /**
     * 创建新的存储卷
     *
     * @param volume 待创建的存储卷
     */
    void create(Volume volume);

    /**
     * 根据ID查找存储卷
     *
     * @param id 存储卷ID
     * @return 查找到的存储卷，若不存在返回空的Optional
     */
    Optional<Volume> findById(String id);

    /**
     * 根据名称和流程定义引用查找存储卷
     *
     * @param name        存储卷名称
     * @param workflowRef 流程定义引用
     * @return 查找到的存储卷，若不存在返回空的Optional
     */
    Optional<Volume> findByNameAndWorkflowRef(String name, String workflowRef);

    /**
     * 根据流程定义引用查找所有关联的存储卷
     *
     * @param workflowRef 流程定义引用
     * @return 关联的存储卷列表
     */
    List<Volume> findByWorkflowRef(String workflowRef);

    /**
     * 根据流程定义引用和作用域查找存储卷
     *
     * @param workflowRef 流程定义引用
     * @param scope       存储卷作用域
     * @return 符合条件的存储卷列表
     */
    List<Volume> findByWorkflowRefAndScope(String workflowRef, Volume.Scope scope);

    /**
     * 激活存储卷，将其绑定到Worker并标记为可用
     *
     * @param volume 待激活的存储卷
     */
    void activate(Volume volume);

    /**
     * 标记存储卷为污染状态（删除失败）
     *
     * @param volume 待标记的存储卷
     */
    void taint(Volume volume);

    /**
     * 清理存储卷，将其标记为清理中状态
     *
     * @param volume 待清理的存储卷
     */
    void clean(Volume volume);

    /**
     * 根据ID删除存储卷
     *
     * @param id 待删除的存储卷ID
     */
    void deleteById(String id);

    /**
     * 根据名称和流程定义引用删除存储卷
     *
     * @param name        存储卷名称
     * @param workflowRef 流程定义引用
     */
    void deleteByNameAndWorkflowRef(String name, String workflowRef);
}
