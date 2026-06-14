package dev.jianmu.infrastructure.mybatis.trigger;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import dev.jianmu.infrastructure.mapper.trigger.WebRequestMapper;
import dev.jianmu.trigger.aggregate.WebRequest;
import dev.jianmu.trigger.repository.WebRequestRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Web 请求仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.trigger 子包，基于 MyBatis 实现 {@link WebRequestRepository}。
 * 提供 Webhook 请求记录的增删改查功能，支持分页查询。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class WebRequestRepositoryImpl implements WebRequestRepository {
    private final WebRequestMapper webRequestMapper;

    public WebRequestRepositoryImpl(WebRequestMapper webRequestMapper) {
        this.webRequestMapper = webRequestMapper;
    }

    /**
     * 新增项目
     * @param webRequest
     * @return 查询结果
     */

    @Override
    public void add(WebRequest webRequest) {
        this.webRequestMapper.add(webRequest);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<WebRequest> findById(String id) {
        return this.webRequestMapper.findById(id);
    }

    /**
     * 新增项目
     * @param webRequest
     * @return 查询结果
     */

    @Override
    public void update(WebRequest webRequest) {
        this.webRequestMapper.update(webRequest);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public Optional<WebRequest> findByTriggerId(String triggerId) {
        return this.webRequestMapper.findByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param projectId
     * @return 查询结果
     */

    @Override
    public Optional<WebRequest> findLatestByProjectId(String projectId) {
        return this.webRequestMapper.findLatestByProjectId(projectId);
    }

    /**
     * 新增项目
     * @param projectId
     * @return 查询结果
     */

    @Override
    public List<WebRequest> findByProjectId(String projectId) {
        return this.webRequestMapper.findByProjectId(projectId);
    }

    public PageInfo<WebRequest> findPage(String projectId, int pageNum, int pageSize) {
        return PageHelper.startPage(pageNum, pageSize)
                .doSelectPageInfo(() -> this.webRequestMapper.findPage(projectId));
    }
}
