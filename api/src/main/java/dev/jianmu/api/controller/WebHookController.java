package dev.jianmu.api.controller;

import dev.jianmu.api.vo.WebhookResult;
import dev.jianmu.application.service.TriggerApplication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.HandlerMapping;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * WebHook控制器
 * <p>
 * 属于api模块controller包，负责接收外部WebHook请求并触发项目执行。
 * 支持GET和POST请求，通过URL路径中的项目名称匹配对应的触发器。
 * </p>
 *
 * @author Ethan Liu
 */
@Controller
@RequestMapping("webhook")
@Tag(name = "WebHook API", description = "WebHook API")
public class WebHookController {
    /** 触发器应用服务 */
    private final TriggerApplication triggerApplication;

    public WebHookController(TriggerApplication triggerApplication) {
        this.triggerApplication = triggerApplication;
    }

    /**
     * 接收WebHook请求并触发项目启动
     *
     * @param request     HTTP请求对象
     * @param contentType 请求内容类型
     * @return Webhook触发结果，包含项目ID和触发器ID
     */
    @RequestMapping(value = "/**", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    @Operation(summary = "触发项目", description = "触发项目启动")
    public WebhookResult receivePostJsonEvent(
        HttpServletRequest request,
        @RequestHeader(value = "Content-Type", required = false, defaultValue = "") String contentType
    ) {
        var path = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        var bestMatchPattern = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        var apm = new AntPathMatcher();
        var projectName = apm.extractPathWithinPattern(bestMatchPattern, path);
        var decodeProjectName = URLDecoder.decode(projectName, StandardCharsets.UTF_8);
        var triggerEvent = this.triggerApplication.receiveHttpEvent(decodeProjectName, request, contentType);
        return WebhookResult.builder()
            .projectId(triggerEvent.getProjectId())
            .triggerId(triggerEvent.getId())
            .build();
    }
}
