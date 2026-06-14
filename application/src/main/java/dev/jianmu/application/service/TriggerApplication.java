package dev.jianmu.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageInfo;
import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.Option;
import com.jayway.jsonpath.PathNotFoundException;
import dev.jianmu.application.dsl.webhook.WebhookDslParser;
import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.el.ElContext;
import dev.jianmu.infrastructure.mybatis.trigger.WebRequestRepositoryImpl;
import dev.jianmu.infrastructure.quartz.PublishJob;
import dev.jianmu.infrastructure.storage.StorageService;
import dev.jianmu.project.repository.ProjectRepository;
import dev.jianmu.secret.aggregate.CredentialManager;
import dev.jianmu.trigger.aggregate.Trigger;
import dev.jianmu.trigger.aggregate.WebRequest;
import dev.jianmu.trigger.aggregate.Webhook;
import dev.jianmu.trigger.event.TriggerEvent;
import dev.jianmu.trigger.event.TriggerEventParameter;
import dev.jianmu.trigger.repository.TriggerEventRepository;
import dev.jianmu.trigger.repository.TriggerRepository;
import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.el.EvaluationContext;
import dev.jianmu.workflow.el.EvaluationResult;
import dev.jianmu.workflow.el.Expression;
import dev.jianmu.workflow.el.ExpressionLanguage;
import dev.jianmu.workflow.repository.ParameterRepository;
import dev.jianmu.workflow.repository.WorkflowRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;

/**
 * 触发器应用服务
 * <p>
 * 属于application模块service包，负责触发器的全生命周期管理。
 * 核心功能包括：Cron定时触发器与Webhook触发器的创建/更新/删除、
 * HTTP事件接收与重试、触发器调度管理、Webhook参数提取与验证等。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
@Slf4j
public class TriggerApplication {
    /** 触发器仓储 */
    private final TriggerRepository triggerRepository;
    /** 触发器事件仓储 */
    private final TriggerEventRepository triggerEventRepository;
    /** 参数仓储 */
    private final ParameterRepository parameterRepository;
    /** 项目仓储 */
    private final ProjectRepository projectRepository;
    /** Web请求仓储实现 */
    private final WebRequestRepositoryImpl webRequestRepositoryImpl;
    /** 流程定义仓储 */
    private final WorkflowRepository workflowRepository;
    /** 密钥凭证管理器 */
    private final CredentialManager credentialManager;
    /** Quartz调度器 */
    private final Scheduler quartzScheduler;
    /** Spring应用事件发布器 */
    private final ApplicationEventPublisher publisher;
    /** JSON序列化工具 */
    private final ObjectMapper objectMapper;
    /** 表达式计算服务 */
    private final ExpressionLanguage expressionLanguage;
    /** 存储服务 */
    private final StorageService storageService;

    public TriggerApplication(
        TriggerRepository triggerRepository,
        TriggerEventRepository triggerEventRepository,
        ParameterRepository parameterRepository,
        ProjectRepository projectRepository,
        WebRequestRepositoryImpl webRequestRepositoryImpl,
        WorkflowRepository workflowRepository,
        CredentialManager credentialManager,
        Scheduler quartzScheduler,
        ApplicationEventPublisher publisher,
        ObjectMapper objectMapper,
        ExpressionLanguage expressionLanguage,
        StorageService storageService) {
        this.triggerRepository = triggerRepository;
        this.triggerEventRepository = triggerEventRepository;
        this.parameterRepository = parameterRepository;
        this.projectRepository = projectRepository;
        this.webRequestRepositoryImpl = webRequestRepositoryImpl;
        this.workflowRepository = workflowRepository;
        this.credentialManager = credentialManager;
        this.quartzScheduler = quartzScheduler;
        this.publisher = publisher;
        this.objectMapper = objectMapper;
        this.expressionLanguage = expressionLanguage;
        this.storageService = storageService;
    }

    /**
     * URL解码
     *
     * @param encoded 编码后的字符串
     * @return 解码后的字符串
     */
    private static String decode(final String encoded) {
        return Optional.ofNullable(encoded)
            .map(e -> URLDecoder.decode(e, StandardCharsets.UTF_8))
            .orElse(null);
    }

    /**
     * 根据触发器ID触发项目执行
     *
     * @param triggerId 触发器ID
     */
    @Transactional
    public void trigger(String triggerId) {
        var trigger = this.triggerRepository.findByTriggerId(triggerId)
            .orElseThrow(() -> new DataNotFoundException("未找到触发器"));
        var project = this.projectRepository.findById(trigger.getProjectId())
            .orElseThrow(() -> new DataNotFoundException("未找到要触发的项目"));
        if (!project.isEnabled()) {
            log.info("当前项目不可触发，请先修改状态");
            return;
        }
        var evt = TriggerEvent.Builder.aTriggerEvent()
            .projectId(trigger.getProjectId())
            .triggerId(trigger.getId())
            .triggerType(trigger.getType().name())
            .build();
        this.triggerEventRepository.save(evt);
        this.publisher.publishEvent(evt);
    }

    /**
     * 通过Webhook请求触发项目执行
     *
     * @param eventParameters 触发事件参数列表
     * @param parameters      参数列表
     * @param webRequest      Webhook请求对象
     * @return 触发事件
     */
    @Transactional
    public TriggerEvent trigger(
        List<TriggerEventParameter> eventParameters,
        List<Parameter> parameters,
        WebRequest webRequest
    ) {
        // 过滤SECRET类型参数不保存
        var eventParametersClean = eventParameters.stream()
            .filter(triggerEventParameter -> !triggerEventParameter.getType().equals("SECRET"))
            .collect(Collectors.toList());
        var parametersClean = parameters.stream()
            .filter(parameter -> !(parameter.getType() == Parameter.Type.SECRET))
            .collect(Collectors.toList());
        var event = TriggerEvent.Builder.aTriggerEvent()
            .triggerId(webRequest.getTriggerId())
            .projectId(webRequest.getProjectId())
            .webRequestId(webRequest.getId())
            .payload(webRequest.getPayload())
            .parameters(eventParametersClean)
            .triggerType(Trigger.Type.WEBHOOK.name())
            .build();
        this.parameterRepository.addAll(parametersClean);
        this.triggerEventRepository.save(event);
        this.publisher.publishEvent(event);
        return event;
    }

    /**
     * 保存或更新项目的Webhook触发器
     *
     * @param projectId 项目ID
     * @param webhook   Webhook配置
     */
    @Transactional
    public void saveOrUpdate(String projectId, Webhook webhook) {
        this.triggerRepository.findByProjectId(projectId)
            .ifPresentOrElse(trigger -> {
                trigger.setType(Trigger.Type.WEBHOOK);
                trigger.setWebhook(webhook);
                trigger.setSchedule(null);
                this.triggerRepository.updateById(trigger);
            }, () -> {
                var trigger = Trigger.Builder.aTrigger()
                    .projectId(projectId)
                    .type(Trigger.Type.WEBHOOK)
                    .webhook(webhook)
                    .build();
                this.triggerRepository.add(trigger);
            });
    }

    /**
     * 保存或更新项目的Cron定时触发器
     *
     * @param projectId 项目ID
     * @param schedule  Cron调度表达式
     */
    @Transactional
    public void saveOrUpdate(String projectId, String schedule) {
        this.triggerRepository.findByProjectId(projectId)
            .ifPresentOrElse(trigger -> {
                try {
                    // 更新schedule
                    trigger.setSchedule(schedule);
                    trigger.setType(Trigger.Type.CRON);
                    trigger.setWebhook(null);
                    // 停止触发器
                    this.quartzScheduler.pauseTrigger(TriggerKey.triggerKey(trigger.getId()));
                    // 卸载任务
                    this.quartzScheduler.unscheduleJob(TriggerKey.triggerKey(trigger.getId()));
                    // 删除任务
                    this.quartzScheduler.deleteJob(JobKey.jobKey(trigger.getId()));
                    var jobDetail = this.createJobDetail(trigger);
                    var cronTrigger = this.createCronTrigger(trigger);
                    this.quartzScheduler.scheduleJob(jobDetail, cronTrigger);
                } catch (SchedulerException e) {
                    log.error("触发器更新失败: {}", e.getMessage());
                    throw new RuntimeException("触发器更新失败");
                }
                this.triggerRepository.updateById(trigger);
            }, () -> {
                var trigger = Trigger.Builder.aTrigger()
                    .projectId(projectId)
                    .type(Trigger.Type.CRON)
                    .schedule(schedule)
                    .build();
                try {
                    var jobDetail = this.createJobDetail(trigger);
                    var cronTrigger = this.createCronTrigger(trigger);
                    quartzScheduler.scheduleJob(jobDetail, cronTrigger);
                } catch (SchedulerException e) {
                    log.error("触发器加载失败: {}", e.getMessage());
                    throw new RuntimeException("触发器加载失败");
                }
                this.triggerRepository.add(trigger);
            });
    }

    /**
     * 根据项目ID删除触发器
     *
     * @param projectId 项目ID
     */
    @Transactional
    public void deleteByProjectId(String projectId) {
        // 删除Cron触发器
        this.triggerRepository.findByProjectId(projectId)
            .ifPresent(trigger -> {
                if (trigger.getType() == Trigger.Type.CRON) {
                    try {
                        // 停止触发器
                        quartzScheduler.pauseTrigger(TriggerKey.triggerKey(trigger.getId()));
                        // 卸载任务
                        quartzScheduler.unscheduleJob(TriggerKey.triggerKey(trigger.getId()));
                        // 删除任务
                        quartzScheduler.deleteJob(JobKey.jobKey(trigger.getId()));
                    } catch (SchedulerException e) {
                        log.error("触发器删除失败: {}", e.getMessage());
                        throw new RuntimeException("触发器删除失败");
                    }
                }
                this.triggerRepository.deleteById(trigger.getId());
            });
    }

    /**
     * 获取项目的下次触发时间
     *
     * @param projectId 项目ID
     * @return 下次触发时间，若非Cron触发器则返回null
     */
    public LocalDateTime getNextFireTime(String projectId) {
        var triggerId = this.triggerRepository.findByProjectId(projectId)
            .filter(trigger -> trigger.getType() == Trigger.Type.CRON)
            .map(Trigger::getId)
            .orElse("");
        if (triggerId.isBlank()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            var schedulerTrigger = this.quartzScheduler.getTrigger(TriggerKey.triggerKey(triggerId));
            if (schedulerTrigger != null) {
                var dateTime = schedulerTrigger.getNextFireTime()
                    .toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                return dateTime;
            }
            return null;
        } catch (SchedulerException e) {
            log.info("未找到触发器： {}", e.getMessage());
            throw new RuntimeException("未找到触发器");
        }
    }

    /**
     * 启动所有Cron触发器
     * <p>
     * 系统启动时调用，加载并调度所有Cron类型的触发器
     * </p>
     */
    public void startTriggers() {
        var triggers = this.triggerRepository.findCronTriggerAll();
        triggers.forEach(trigger -> {
            var cronTrigger = this.createCronTrigger(trigger);
            var jobDetail = this.createJobDetail(trigger);
            try {
                if (this.quartzScheduler.checkExists(jobDetail.getKey())) {
                    return;
                }
                quartzScheduler.scheduleJob(jobDetail, cronTrigger);
            } catch (SchedulerException e) {
                log.error("触发器加载失败: {}", e.getMessage());
                throw new RuntimeException("触发器加载失败");
            }
        });
        try {
            quartzScheduler.start();
        } catch (SchedulerException e) {
            log.error("触发器启动失败: {}", e.getMessage());
            throw new RuntimeException("触发器启动失败");
        }
    }

    /**
     * 创建Cron触发器
     *
     * @param trigger 触发器对象
     * @return CronTrigger对象
     */
    private CronTrigger createCronTrigger(Trigger trigger) {
        var builder = CronScheduleBuilder.cronSchedule(trigger.getSchedule());
        return TriggerBuilder.newTrigger()
            .withIdentity(TriggerKey.triggerKey(trigger.getId()))
            .usingJobData("triggerId", trigger.getId())
            .withSchedule(builder)
            .build();
    }

    /**
     * 创建Quartz任务详情
     *
     * @param trigger 触发器对象
     * @return JobDetail对象
     */
    private JobDetail createJobDetail(Trigger trigger) {
        return JobBuilder.newJob()
            .withIdentity(JobKey.jobKey(trigger.getId()))
            .ofType(PublishJob.class)
            .build();
    }

    /**
     * 根据触发事件ID查找触发事件
     *
     * @param triggerEventId 触发事件ID
     * @return 触发事件
     */
    public TriggerEvent findTriggerEvent(String triggerEventId) {
        var event = this.triggerEventRepository.findById(triggerEventId)
            .orElseThrow(() -> new DataNotFoundException("未找到该触发事件"));
        if ("WEBHOOK".equals(event.getTriggerType()) && ObjectUtils.isEmpty(event.getPayload())) {
            event.setPayload(this.storageService.readWebhook(event.getWebRequestId()));
        }
        return event;
    }

    /**
     * 分页查询项目的Web请求记录
     *
     * @param projectId 项目ID
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @return Web请求分页信息
     */
    public PageInfo<WebRequest> findWebRequestPage(String projectId, int pageNum, int pageSize) {
        return this.webRequestRepositoryImpl.findPage(projectId, pageNum, pageSize);
    }

    /**
     * 获取项目的Webhook URL
     *
     * @param projectId 项目ID
     * @return Webhook URL路径
     */
    public String getWebhookUrl(String projectId) {
        var project = this.projectRepository.findById(projectId)
            .orElseThrow(() -> new DataNotFoundException("未找到该项目"));
        return "/webhook/" + URLEncoder.encode(project.getWorkflowName(), StandardCharsets.UTF_8);
    }

    /**
     * 重试HTTP触发事件
     *
     * @param webRequestId Web请求ID
     */
    public void retryHttpEvent(String webRequestId) {
        var webRequest = this.webRequestRepositoryImpl.findById(webRequestId)
            .orElseThrow(() -> new DataNotFoundException("未找到可重试的记录"));
        var newWebRequest = WebRequest.Builder.aWebRequest()
            .payload(this.storageService.readWebhook(webRequest.getId()))
            .userAgent(webRequest.getUserAgent())
            .statusCode(WebRequest.StatusCode.OK)
            .build();
        this.writeWebhook(newWebRequest.getId(), newWebRequest.getPayload());
        var project = this.projectRepository.findById(webRequest.getProjectId())
            .orElseThrow(() -> {
                newWebRequest.setStatusCode(WebRequest.StatusCode.NOT_FOUND);
                newWebRequest.setErrorMsg("未找到项目ID: " + webRequest.getProjectId());
                this.webRequestRepositoryImpl.add(newWebRequest);
                return new DataNotFoundException("未找到项目ID: " + webRequest.getProjectId());
            });
        if (!project.isEnabled()) {
            throw new RuntimeException("当前项目不可触发，请先修改状态");
        }
        newWebRequest.setProjectId(project.getId());
        newWebRequest.setWorkflowRef(project.getWorkflowRef());
        newWebRequest.setWorkflowVersion(project.getWorkflowVersion());
        var trigger = this.triggerRepository.findByProjectId(project.getId())
            .orElseThrow(() -> {
                newWebRequest.setStatusCode(WebRequest.StatusCode.NOT_FOUND);
                newWebRequest.setErrorMsg("项目：" + project.getWorkflowName() + " 未找到触发器");
                this.webRequestRepositoryImpl.add(newWebRequest);
                return new DataNotFoundException("项目：" + project.getWorkflowName() + " 未找到触发器");
            });
        newWebRequest.setTriggerId(trigger.getId());
        if (trigger.getType() != Trigger.Type.WEBHOOK) {
            newWebRequest.setStatusCode(WebRequest.StatusCode.NOT_ACCEPTABLE);
            newWebRequest.setErrorMsg("项目：" + project.getWorkflowName() + " 未找到触发器");
            this.webRequestRepositoryImpl.add(newWebRequest);
            throw new IllegalArgumentException("项目：" + project.getWorkflowName() + "触发器类型错误");
        }
        // 创建表达式上下文
        var context = new ElContext();
        // 提取参数
        var webhook = trigger.getWebhook();
        List<TriggerEventParameter> eventParameters = new ArrayList<>();
        List<Parameter> parameters = new ArrayList<>();
        if (webhook.getParam() != null) {
            webhook.getParam().forEach(webhookParameter -> {
                var value = this.extractParameter(newWebRequest.getPayload(), webhookParameter.getExp(), webhookParameter.getType());
                if (value == null && webhookParameter.isRequired()) {
                    newWebRequest.setStatusCode(WebRequest.StatusCode.PARAMETER_WAS_NULL);
                    newWebRequest.setErrorMsg("触发器参数" + webhookParameter.getName() + "的值为null");
                    this.webRequestRepositoryImpl.add(newWebRequest);
                    throw new IllegalArgumentException("项目：" + project.getWorkflowName() + " 触发器参数" + webhookParameter.getName() + "的值为null");
                }
                Parameter<?> parameter = Parameter.Type
                    .getTypeByName(webhookParameter.getType())
                    .newParameter(value == null ? webhookParameter.getDefaultValue() : value);
                var eventParameter = TriggerEventParameter.Builder.aTriggerParameter()
                    .name(webhookParameter.getName())
                    .type(webhookParameter.getType())
                    .value(parameter.getStringValue())
                    .parameterId(parameter.getId())
                    .build();
                parameters.add(parameter);
                eventParameters.add(eventParameter);
                context.add("trigger", eventParameter.getName(), parameter);
            });
        }
        // 验证Auth
        if (webhook.getAuth() != null) {
            var auth = webhook.getAuth();
            var authToken = this.calculateExp(auth.getToken(), context);
            var authValue = this.findSecret(auth.getValue());
            if (authToken.getType() != Parameter.Type.STRING) {
                log.warn("Auth Token表达式计算错误");
                newWebRequest.setStatusCode(WebRequest.StatusCode.UNAUTHORIZED);
                newWebRequest.setErrorMsg("Auth Token表达式计算错误");
                this.webRequestRepositoryImpl.add(newWebRequest);
                return;
            }
            if (!authToken.getValue().equals(authValue)) {
                log.warn("Webhook密钥不匹配");
                newWebRequest.setStatusCode(WebRequest.StatusCode.UNAUTHORIZED);
                newWebRequest.setErrorMsg("Webhook密钥不匹配");
                this.webRequestRepositoryImpl.add(newWebRequest);
                return;
            }
        }
        // 验证Matcher
        if (webhook.getOnly() != null) {
            var res = this.calculateExp(webhook.getOnly(), context);
            if (res.getType() != Parameter.Type.BOOL || !((Boolean) res.getValue())) {
                log.warn("Only计算不匹配，计算结果为：{}", res.getStringValue());
                newWebRequest.setStatusCode(WebRequest.StatusCode.NOT_ACCEPTABLE);
                newWebRequest.setErrorMsg("Only计算不匹配，计算结果为：" + res.getStringValue());
                this.webRequestRepositoryImpl.add(newWebRequest);
                return;
            }
        }
        this.webRequestRepositoryImpl.add(newWebRequest);
        this.trigger(eventParameters, parameters, newWebRequest);
    }

    /**
     * 接收HTTP触发事件
     * <p>
     * 解析HTTP请求，提取Webhook参数，验证Auth和Only条件后触发项目执行
     * </p>
     *
     * @param projectName 项目名称
     * @param request     HTTP请求
     * @param contentType 内容类型
     * @return 触发事件
     */
    public TriggerEvent receiveHttpEvent(String projectName, HttpServletRequest request, String contentType) {
        var webRequest = this.createWebRequest(request, contentType);
        this.writeWebhook(webRequest.getId(), webRequest.getPayload());
        var project = this.projectRepository.findByName(projectName)
            .orElseThrow(() -> {
                webRequest.setStatusCode(WebRequest.StatusCode.NOT_FOUND);
                webRequest.setErrorMsg("未找到项目: " + projectName);
                this.webRequestRepositoryImpl.add(webRequest);
                return new DataNotFoundException("未找到项目: " + projectName);
            });
        if (!project.isEnabled()) {
            throw new RuntimeException("当前项目不可触发，请先修改状态");
        }
        webRequest.setProjectId(project.getId());
        webRequest.setWorkflowRef(project.getWorkflowRef());
        webRequest.setWorkflowVersion(project.getWorkflowVersion());
        var trigger = this.triggerRepository.findByProjectId(project.getId())
            .orElseThrow(() -> {
                webRequest.setStatusCode(WebRequest.StatusCode.NOT_FOUND);
                webRequest.setErrorMsg("项目：" + projectName + " 未找到触发器");
                this.webRequestRepositoryImpl.add(webRequest);
                return new DataNotFoundException("项目：" + projectName + " 未找到触发器");
            });
        webRequest.setTriggerId(trigger.getId());
        if (trigger.getType() != Trigger.Type.WEBHOOK) {
            webRequest.setStatusCode(WebRequest.StatusCode.NOT_ACCEPTABLE);
            webRequest.setErrorMsg("项目：" + projectName + " 未找到触发器");
            this.webRequestRepositoryImpl.add(webRequest);
            throw new IllegalArgumentException("项目：" + projectName + "触发器类型错误");
        }
        // 创建表达式上下文
        var context = new ElContext();
        // 提取参数
        var webhook = trigger.getWebhook();
        List<TriggerEventParameter> eventParameters = new ArrayList<>();
        List<Parameter> parameters = new ArrayList<>();
        if (webhook.getParam() != null) {
            webhook.getParam().forEach(webhookParameter -> {
                var value = this.extractParameter(webRequest.getPayload(), webhookParameter.getExp(), webhookParameter.getType());
                if (value == null && webhookParameter.isRequired()) {
                    webRequest.setStatusCode(WebRequest.StatusCode.PARAMETER_WAS_NULL);
                    webRequest.setErrorMsg("未找到触发器参数：" + webhookParameter.getName());
                    this.webRequestRepositoryImpl.add(webRequest);
                    throw new IllegalArgumentException("未找到触发器参数：" + webhookParameter.getName());
                }
                Parameter<?> parameter = Parameter.Type
                    .getTypeByName(webhookParameter.getType())
                    .newParameter(value == null ? webhookParameter.getDefaultValue() : value);
                var eventParameter = TriggerEventParameter.Builder.aTriggerParameter()
                    .name(webhookParameter.getName())
                    .type(webhookParameter.getType())
                    .value(parameter.getStringValue())
                    .parameterId(parameter.getId())
                    .build();
                parameters.add(parameter);
                eventParameters.add(eventParameter);
                context.add("trigger", eventParameter.getName(), parameter);
            });
        }
        // 验证Auth
        if (webhook.getAuth() != null) {
            var auth = webhook.getAuth();
            var authToken = this.calculateExp(auth.getToken(), context);
            var authValue = this.findSecret(auth.getValue());
            if (authToken.getType() != Parameter.Type.STRING) {
                log.warn("Auth Token表达式计算错误");
                webRequest.setStatusCode(WebRequest.StatusCode.UNAUTHORIZED);
                webRequest.setErrorMsg("Auth Token表达式计算错误");
                this.webRequestRepositoryImpl.add(webRequest);
                throw new RuntimeException("Auth Token表达式计算错误");
            }
            if (!authToken.getValue().equals(authValue)) {
                log.warn("Webhook密钥不匹配");
                webRequest.setStatusCode(WebRequest.StatusCode.UNAUTHORIZED);
                webRequest.setErrorMsg("Webhook密钥不匹配");
                this.webRequestRepositoryImpl.add(webRequest);
                throw new RuntimeException("Webhook密钥不匹配");
            }
        }
        // 验证Matcher
        if (webhook.getOnly() != null) {
            var res = this.calculateExp(webhook.getOnly(), context);
            if (res.getType() != Parameter.Type.BOOL || !((Boolean) res.getValue())) {
                log.warn("Only计算不匹配，计算结果为：{}", res.getStringValue());
                webRequest.setStatusCode(WebRequest.StatusCode.NOT_ACCEPTABLE);
                webRequest.setErrorMsg("Only计算不匹配，计算结果为：" + res.getStringValue());
                this.webRequestRepositoryImpl.add(webRequest);
                throw new RuntimeException("Only计算不匹配，计算结果为：" + res.getStringValue());
            }
        }
        this.webRequestRepositoryImpl.add(webRequest);
        return this.trigger(eventParameters, parameters, webRequest);
    }

    /**
     * 写入Webhook请求负载到存储
     *
     * @param webhookRequestId Webhook请求ID
     * @param payload          请求负载内容
     */
    private void writeWebhook(String webhookRequestId, String payload) {
        try (var webhookWriter = this.storageService.writeWebhook(webhookRequestId)) {
            webhookWriter.write(payload);
            webhookWriter.flush();
        } catch (IOException e) {
            log.error("写入webhook文件异常:", e);
        }
    }

    /**
     * 查找密钥值
     *
     * @param secretExp 密钥表达式
     * @return 密钥值
     */
    private String findSecret(String secretExp) {
        var secret = this.isSecret(secretExp);
        if (secret == null) {
            throw new IllegalArgumentException("密钥参数格式错误：" + secretExp);
        }
        // 处理密钥类型参数, 获取值后转换为String类型参数
        var strings = secret.split("\\.");
        var kv = this.credentialManager.findByNamespaceNameAndKey(strings[0], strings[1])
            .orElseThrow(() -> new DataNotFoundException("未找到密钥"));
        return kv.getValue();
    }

    /**
     * 判断参数值是否为密钥表达式
     *
     * @param paramValue 参数值
     * @return 密钥标识字符串，若不是密钥表达式则返回null
     */
    private String isSecret(String paramValue) {
        Pattern pattern = Pattern.compile("^\\(\\(([a-zA-Z0-9_-]+\\.+[a-zA-Z0-9_-]+)\\)\\)$");
        Matcher matcher = pattern.matcher(paramValue);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 计算表达式
     * <p>
     * 支持密钥表达式和EL表达式的计算
     * </p>
     *
     * @param exp     表达式字符串
     * @param context 表达式求值上下文
     * @return 计算结果参数
     */
    private Parameter<?> calculateExp(String exp, EvaluationContext context) {
        // 密钥类型单独处理
        var secret = this.isSecret(exp);
        if (secret != null) {
            return Parameter.Type.SECRET.newParameter(secret);
        }
        String el;
        if (isEl(exp)) {
            el = exp;
        } else {
            el = "`" + exp + "`";
        }
        // 计算参数表达式
        Expression expression = expressionLanguage.parseExpression(el);
        EvaluationResult evaluationResult = expressionLanguage.evaluateExpression(expression, context);
        if (evaluationResult.isFailure()) {
            var errorMsg = "表达式：" + exp +
                " 计算错误: " + evaluationResult.getFailureMessage();
            throw new RuntimeException(errorMsg);
        }
        return evaluationResult.getValue();
    }

    /**
     * 判断字符串是否为EL表达式
     *
     * @param paramValue 参数值
     * @return 是否为EL表达式
     */
    private boolean isEl(String paramValue) {
        Pattern pattern = Pattern.compile("^\\(");
        Matcher matcher = pattern.matcher(paramValue);
        return matcher.lookingAt();
    }

    /**
     * 从请求负载中提取参数值
     *
     * @param payload     请求负载JSON字符串
     * @param exp         JSONPath表达式
     * @param webhookType 参数类型
     * @return 提取的参数值，未找到时返回null
     */
    private Object extractParameter(String payload, String exp, String webhookType) {
        if (exp.startsWith("$.header.")) {
            exp = exp.toLowerCase(Locale.ROOT);
        }
        Object document = Configuration.defaultConfiguration()
            .jsonProvider().parse(payload);
        try {
            var conf = Configuration.defaultConfiguration()
                .addOptions(Option.ALWAYS_RETURN_LIST, Option.DEFAULT_PATH_LEAF_TO_NULL);
            List<?> vars = JsonPath.using(conf).parse(document).read(exp);
            if (vars.isEmpty()) {
                return null;
            }
            var type = Parameter.Type.getTypeByName(webhookType);
            if (type == Parameter.Type.SECRET || type == Parameter.Type.STRING) {
                return vars.get(0) == null ? null : vars.get(0).toString().trim();
            }
            return vars.get(0);
        } catch (PathNotFoundException e) {
            return null;
        }
    }

    /**
     * 从HTTP请求创建WebRequest对象
     * <p>
     * 解析请求头、查询参数和请求体，构建结构化的JSON负载
     * </p>
     *
     * @param request     HTTP请求
     * @param contentType 内容类型
     * @return WebRequest对象
     */
    private WebRequest createWebRequest(HttpServletRequest request, String contentType) {
        try {
            // Get body
            var body = request.getReader()
                .lines()
                .collect(Collectors.joining(System.lineSeparator()));
            // Create root node
            var root = this.objectMapper.createObjectNode();
            // Headers node
            Map<String, List<String>> headers = Collections.list(request.getHeaderNames())
                .stream()
                .collect(Collectors.toMap(
                    Function.identity(),
                    h -> Collections.list(request.getHeaders(h))
                ));
            var headerNode = root.putObject("header");
            headers.forEach((key, value) -> {
                if (value.size() > 1) {
                    var item = headerNode.putArray(key);
                    value.forEach(item::add);
                } else {
                    headerNode.put(key, value.get(0));
                }
            });
            // Query String node
            var url = request.getRequestURL().toString();
            var queryString = request.getQueryString();
            MultiValueMap<String, String> parameters =
                UriComponentsBuilder.fromUriString(url + "?" + queryString).build().getQueryParams();
            var queryNode = root.putObject("query");
            parameters.forEach((key, value) -> {
                if ("null".equals(key)) {
                    return;
                }
                if (value.size() > 1) {
                    var item = queryNode.putArray(key);
                    value.forEach(item::add);
                } else {
                    queryNode.put(key, value.get(0));
                }
            });
            // Body node
            var bodyNode = root.putObject("body");
            if (contentType.contains("application/json")) {
                // Body Json node
                var bodyJson = this.objectMapper.readTree(body);
                bodyNode.set("json", bodyJson);
            } else if (contentType.contains("application/x-www-form-urlencoded")) {
                // Body Form node
                var formNode = bodyNode.putObject("form");
                var formMap = Pattern.compile("&")
                    .splitAsStream(body)
                    .map(s -> Arrays.copyOf(s.split("=", 2), 2))
                    .collect(groupingBy(s -> decode(s[0]), mapping(s -> decode(s[1]), toList())));
                formMap.forEach((key, value) -> {
                    if (value.size() > 1) {
                        var item = formNode.putArray(key);
                        value.forEach(item::add);
                    } else {
                        formNode.put(key, value.get(0));
                    }
                });
            } else if (contentType.contains("text/plain")) {
                // Body Text node
                bodyNode.put("text", body);
            }
            return WebRequest.Builder.aWebRequest()
                .userAgent(request.getHeader("User-Agent"))
                .payload(root.toString())
                .statusCode(WebRequest.StatusCode.OK)
                .build();
        } catch (Exception e) {
            return WebRequest.Builder.aWebRequest()
                .userAgent(request.getHeader("User-Agent"))
                .statusCode(WebRequest.StatusCode.UNKNOWN)
                .errorMsg(e.getMessage())
                .build();
        }
    }

    /**
     * 获取Webhook参数信息
     *
     * @param id Web请求ID
     * @return Webhook参数对象
     */
    public dev.jianmu.application.dsl.webhook.Webhook getWebhookParam(String id) {
        var webRequest = this.webRequestRepositoryImpl.findById(id)
            .orElseThrow(() -> new DataNotFoundException("未找到Webhook请求"));
        var workflow = this.workflowRepository.findByRefAndVersion(webRequest.getWorkflowRef(), webRequest.getWorkflowVersion())
            .orElseThrow(() -> new DataNotFoundException("未找到流程定义"));
        dev.jianmu.application.dsl.webhook.Webhook trigger = WebhookDslParser.parse(workflow.getDslText()).getTrigger();
        if (trigger.getParam() == null) {
            return trigger;
        }
        if (ObjectUtils.isEmpty(webRequest.getPayload())) {
            webRequest.setPayload(this.storageService.readWebhook(webRequest.getId()));
        }
        trigger.getParam().forEach(webhookParameter -> {
            var value = this.extractParameter(webRequest.getPayload(), webhookParameter.getExp(), webhookParameter.getType());
            webhookParameter.setValue(value == null ? webhookParameter.getDefaultValue() : value);
        });
        return trigger;
    }

    /**
     * 更新触发器状态
     * <p>
     * 当Webhook触发器对应的流程已达到最大并发数时，更新Web请求状态为ALREADY_RUNNING
     * </p>
     *
     * @param triggerId   触发器ID
     * @param triggerType 触发器类型
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateTriggerStatus(String triggerId, String triggerType) {
        if (!triggerType.equals(Trigger.Type.WEBHOOK.name())) {
            return;
        }
        var triggerEvent = this.triggerEventRepository.findById(triggerId)
            .orElseThrow(() -> new DataNotFoundException("未找到触发器"));
        var webRequest = this.webRequestRepositoryImpl.findById(triggerEvent.getWebRequestId())
            .orElseThrow(() -> new DataNotFoundException("未找到Webhook请求"));
        webRequest.setStatusCode(WebRequest.StatusCode.ALREADY_RUNNING);
        webRequest.setErrorMsg("待执行流程数已超过最大值");
        this.webRequestRepositoryImpl.update(webRequest);
    }

    /**
     * 根据ID查找Web请求
     *
     * @param webRequestId Web请求ID
     * @return 包含Web请求的Optional
     */
    public Optional<WebRequest> findWebRequestById(String webRequestId) {
        return this.webRequestRepositoryImpl.findById(webRequestId);
    }

    /**
     * 根据项目ID查找触发器
     *
     * @param projectId 项目ID
     * @return 包含触发器的Optional
     */
    public Optional<Trigger> findTrigger(String projectId) {
        return this.triggerRepository.findByProjectId(projectId);
    }

    /**
     * 查找项目最新的Web请求记录
     *
     * @param projectId 项目ID
     * @return 包含最新Web请求的Optional
     */
    public Optional<WebRequest> findLatestWebRequest(String projectId) {
        return this.webRequestRepositoryImpl.findLatestByProjectId(projectId);
    }
}
