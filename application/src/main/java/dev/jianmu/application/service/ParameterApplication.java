package dev.jianmu.application.service;

import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.repository.ParameterRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * 参数应用服务
 * <p>
 * 属于application模块service包，负责参数的批量查询功能。
 * 提供根据参数ID集合批量查询参数的能力。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
public class ParameterApplication {

    /** 参数仓储 */
    private final ParameterRepository parameterRepository;

    public ParameterApplication(
            ParameterRepository parameterRepository
    ) {
        this.parameterRepository = parameterRepository;
    }

    /**
     * 根据ID集合批量查询参数
     *
     * @param ids 参数ID集合
     * @return 参数列表
     */
    public List<Parameter> findParameters(Set<String> ids) {
        return this.parameterRepository.findByIds(ids);
    }
}
