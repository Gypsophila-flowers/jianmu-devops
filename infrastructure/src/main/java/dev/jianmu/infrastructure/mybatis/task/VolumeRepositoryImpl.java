package dev.jianmu.infrastructure.mybatis.task;

import dev.jianmu.infrastructure.mapper.task.VolumeMapper;
import dev.jianmu.task.aggregate.Volume;
import dev.jianmu.task.repository.VolumeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 卷仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.task 子包，基于 MyBatis 实现 {@link VolumeRepository}。
 * 提供卷的创建、查询、激活、污点和清理等功能。
 * </p>
 *
 * @author <a href="https://gitee.com/ethan-liu">Ethan Liu</a>
 */
@Repository
public class VolumeRepositoryImpl implements VolumeRepository {
    private final VolumeMapper volumeMapper;

    public VolumeRepositoryImpl(VolumeMapper volumeMapper) {
        this.volumeMapper = volumeMapper;
    }

    /**
     * 新增项目
     * @param volume
     * @return 查询结果
     */

    @Override
    public void create(Volume volume) {
        this.volumeMapper.create(volume);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<Volume> findById(String id) {
        return this.volumeMapper.findById(id);
    }

    /**
     * 新增项目
     * @param name
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public Optional<Volume> findByNameAndWorkflowRef(String name, String workflowRef) {
        return this.volumeMapper.findByNameAndWorkflowRef(name, workflowRef);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public List<Volume> findByWorkflowRef(String workflowRef) {
        return this.volumeMapper.findByWorkflowRef(workflowRef);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @param scope
     * @return 查询结果
     */

    @Override
    public List<Volume> findByWorkflowRefAndScope(String workflowRef, Volume.Scope scope) {
        return this.volumeMapper.findByWorkflowRefAndScope(workflowRef, scope);
    }

    /**
     * activate
     * @param volume
     * @return 查询结果
     */

    @Override
    public void activate(Volume volume) {
        this.volumeMapper.activate(volume);
    }

    /**
     * taint
     * @param volume
     * @return 查询结果
     */

    @Override
    public void taint(Volume volume) {
        this.volumeMapper.taint(volume);
    }

    /**
     * clean
     * @param volume
     * @return 查询结果
     */

    @Override
    public void clean(Volume volume) {
        this.volumeMapper.clean(volume);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public void deleteById(String id) {
        this.volumeMapper.deleteById(id);
    }

    /**
     * 新增项目
     * @param name
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public void deleteByNameAndWorkflowRef(String name, String workflowRef) {
        this.volumeMapper.deleteByNameAndWorkflowRef(name, workflowRef);
    }
}
