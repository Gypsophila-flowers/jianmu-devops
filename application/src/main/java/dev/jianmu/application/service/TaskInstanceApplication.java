package dev.jianmu.application.service;

import dev.jianmu.task.aggregate.InstanceParameter;
import dev.jianmu.task.aggregate.TaskInstance;
import dev.jianmu.task.repository.InstanceParameterRepository;
import dev.jianmu.task.repository.TaskInstanceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 任务实例应用服务
 * <p>
 * 属于application模块service包，负责任务实例的查询功能。
 * 提供按实例ID、业务ID等条件查询任务实例及其参数的能力。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
public class TaskInstanceApplication {
    /** 任务实例仓储 */
    private final TaskInstanceRepository taskInstanceRepository;
    /** 实例参数仓储 */
    private final InstanceParameterRepository instanceParameterRepository;

    public TaskInstanceApplication(
            TaskInstanceRepository taskInstanceRepository,
            InstanceParameterRepository instanceParameterRepository
    ) {
        this.taskInstanceRepository = taskInstanceRepository;
        this.instanceParameterRepository = instanceParameterRepository;
    }

    /**
     * 根据实例ID查找输入输出参数
     *
     * @param instanceId 任务实例ID
     * @return 实例参数列表
     */
    public List<InstanceParameter> findParameters(String instanceId) {
        return this.instanceParameterRepository.findByInstanceId(instanceId);
    }

    /**
     * 根据业务ID查找任务实例列表
     *
     * @param businessId 业务ID
     * @return 任务实例列表
     */
    public List<TaskInstance> findByBusinessId(String businessId) {
        return this.taskInstanceRepository.findByBusinessId(businessId);
    }

    /**
     * 根据业务ID查找最大序号的任务实例
     *
     * @param businessId 业务ID
     * @return 包含最大序号任务实例的Optional
     */
    public Optional<TaskInstance> findByBusinessIdAndMaxSerialNo(String businessId) {
        return this.taskInstanceRepository.findByBusinessIdAndMaxSerialNo(businessId);
    }

    /**
     * 根据实例ID查找任务实例
     *
     * @param instanceId 任务实例ID
     * @return 包含任务实例的Optional
     */
    public Optional<TaskInstance> findById(String instanceId) {
        return this.taskInstanceRepository.findById(instanceId);
    }
}
