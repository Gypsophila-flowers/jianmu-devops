package dev.jianmu.api.controller;

import com.github.pagehelper.PageInfo;
import dev.jianmu.api.dto.WebRequestDto;
import dev.jianmu.api.vo.WebRequestPayloadVo;
import dev.jianmu.api.vo.WebhookParamVo;
import dev.jianmu.application.service.TriggerApplication;
import dev.jianmu.infrastructure.storage.StorageService;
import dev.jianmu.trigger.aggregate.WebRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 触发器控制器
 * <p>
 * 属于api模块controller包，提供Webhook请求记录查询、Payload获取、
 * 请求重试以及Webhook参数获取等触发器管理功能。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("trigger")
@Tag(name = "Trigger", description = "Trigger API")
@SecurityRequirement(name = "bearerAuth")
public class TriggerController {
    /** 触发器应用服务 */
    private final TriggerApplication triggerApplication;
    /** 存储服务，用于读取Webhook Payload */
    private final StorageService storageService;

    public TriggerController(TriggerApplication triggerApplication, StorageService storageService) {
        this.triggerApplication = triggerApplication;
        this.storageService = storageService;
    }

    /**
     * 分页查询Webhook请求列表
     *
     * @param dto Webhook请求查询参数DTO
     * @return Webhook请求分页信息
     */
    @GetMapping("/web_requests")
    @Operation(summary = "分页返回Webhook请求列表", description = "分页返回Webhook请求列表")
    public PageInfo<WebRequest> listWebRequest(@Validated WebRequestDto dto) {
        return this.triggerApplication.findWebRequestPage(dto.getProjectId(), dto.getPageNum(), dto.getPageSize());
    }

    /**
     * 获取Webhook请求的Payload数据
     *
     * @param webRequestId Webhook请求ID
     * @return Webhook请求Payload视图对象
     */
    @GetMapping("/web_requests/{webRequestId}/payload")
    @Operation(summary = "获取payload", description = "获取webhook请求的payload")
    public WebRequestPayloadVo getPayload(@PathVariable String webRequestId) {
        return this.triggerApplication.findWebRequestById(webRequestId)
                .map(webRequest -> WebRequestPayloadVo.builder()
                        .payload(ObjectUtils.isEmpty(webRequest.getPayload()) ? this.storageService.readWebhook(webRequest.getId()) : webRequest.getPayload())
                        .build())
                .orElse(WebRequestPayloadVo.builder()
                        .payload(null)
                        .build());
    }

    /**
     * 重试Webhook请求
     *
     * @param webRequestId Webhook请求ID
     */
    @PostMapping("/retry/{webRequestId}")
    @Operation(summary = "Webhook请求重试", description = "Webhook请求重试")
    public void retry(@PathVariable String webRequestId) {
        this.triggerApplication.retryHttpEvent(webRequestId);
    }

    /**
     * 获取Webhook参数配置
     *
     * @param id Webhook请求ID
     * @return Webhook参数视图对象
     */
    @GetMapping("/web_requests/{id}/trigger")
    @Operation(summary = "获取webhook参数", description = "获取webhook参数")
    public WebhookParamVo getWebhookParam(@PathVariable String id) {
        var webhook = this.triggerApplication.getWebhookParam(id);
        return WebhookParamVo.builder()
                .param(webhook.getParam())
                .auth(webhook.getAuth())
                .only(webhook.getOnly())
                .build();
    }
}
