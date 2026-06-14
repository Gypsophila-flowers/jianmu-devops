package dev.jianmu.api.eventhandler;

import dev.jianmu.application.service.CacheApplication;
import dev.jianmu.task.event.VolumeCreatedEvent;
import dev.jianmu.task.event.VolumeDeletedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 存储卷事件处理器
 * <p>
 * 属于api模块eventhandler包，监听Volume创建和删除事件，
 * 同步更新缓存应用中的缓存记录。
 * </p>
 *
 * @author Daihw
 */
@Component
@Slf4j
public class VolumeEventHandler {
    /** 缓存应用服务 */
    private final CacheApplication cacheApplication;

    public VolumeEventHandler(CacheApplication cacheApplication) {
        this.cacheApplication = cacheApplication;
    }

    /**
     * 处理Volume创建事件，创建缓存记录
     *
     * @param event Volume创建事件
     */
    @EventListener
    public void handlerVolumeCreatedEvent(VolumeCreatedEvent event) {
        this.cacheApplication.create(event.getWorkflowRef(), event.getName());
    }

    /**
     * 处理Volume删除事件，根据删除类型清理缓存记录
     *
     * @param event Volume删除事件
     */
    @EventListener
    public void handlerVolumeDeletedEvent(VolumeDeletedEvent event) {
        switch (event.deletedType) {
            case ID:
                this.cacheApplication.deleteById(event.getId());
                break;
            case NAME:
                this.cacheApplication.deleteByNameAndWorkflowRef(event.getName(), event.getWorkflowRef());
                break;
            case REF:
                this.cacheApplication.deleteByWorkflowRef(event.getWorkflowRef());
                break;
        }
    }
}
