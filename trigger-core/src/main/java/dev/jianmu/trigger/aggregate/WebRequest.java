package dev.jianmu.trigger.aggregate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Webhook 请求记录实体
 * <p>
 * 属于 trigger-core 模块，是触发器聚合中的 Webhook 请求记录实体。
 * 记录每次 Webhook 请求的详细信息，包括请求负载、来源项目、关联流程、
 * 请求状态和错误信息等。用于追踪和审计 Webhook 触发的完整请求生命周期。
 * </p>
 *
 * @author Ethan Liu
 */
public class WebRequest {
    /**
     * Webhook 请求状态码枚举
     * <p>
     * 定义 Webhook 请求处理结果的各种状态：
     * <ul>
     *   <li>OK - 请求处理成功</li>
     *   <li>NOT_ACCEPTABLE - 请求不被接受</li>
     *   <li>UNAUTHORIZED - 认证失败</li>
     *   <li>NOT_FOUND - 未找到对应资源</li>
     *   <li>ALREADY_RUNNING - 流程已在运行中</li>
     *   <li>PARAMETER_WAS_NULL - 参数为空</li>
     *   <li>UNKNOWN - 未知错误</li>
     * </ul>
     * </p>
     */
    public enum StatusCode {
        OK,
        NOT_ACCEPTABLE,
        UNAUTHORIZED,
        NOT_FOUND,
        ALREADY_RUNNING,
        PARAMETER_WAS_NULL,
        UNKNOWN
    }

    /** 请求唯一标识 */
    private String id;
    /** 关联的项目ID */
    private String projectId;
    /** 关联的流程唯一引用标识 */
    private String workflowRef;
    /** 关联的流程版本 */
    private String workflowVersion;
    /** 关联的触发器ID */
    private String triggerId;
    /** 请求来源的 User-Agent 信息 */
    private String userAgent;
    /** Webhook 请求的原始负载内容 */
    private String payload;
    /** 请求处理结果状态码 */
    private StatusCode statusCode;
    /** 请求处理过程中的错误信息 */
    private String errorMsg;
    /** 请求发生的时间 */
    private LocalDateTime requestTime;

    /**
     * 设置请求负载内容
     *
     * @param payload Webhook 请求的原始负载内容
     */
    public void setPayload(String payload) {
        this.payload = payload;
    }

    /**
     * 设置请求状态码
     *
     * @param statusCode 请求处理结果状态码
     */
    public void setStatusCode(StatusCode statusCode) {
        this.statusCode = statusCode;
    }

    /**
     * 设置错误信息
     *
     * @param errorMsg 请求处理过程中的错误信息
     */
    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    /**
     * 设置关联的项目ID
     *
     * @param projectId 项目ID
     */
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    /**
     * 设置关联的流程唯一引用标识
     *
     * @param workflowRef 流程唯一引用标识
     */
    public void setWorkflowRef(String workflowRef) {
        this.workflowRef = workflowRef;
    }

    /**
     * 设置关联的流程版本
     *
     * @param workflowVersion 流程版本号
     */
    public void setWorkflowVersion(String workflowVersion) {
        this.workflowVersion = workflowVersion;
    }

    /**
     * 设置关联的触发器ID
     *
     * @param triggerId 触发器ID
     */
    public void setTriggerId(String triggerId) {
        this.triggerId = triggerId;
    }

    /**
     * 获取请求唯一标识
     *
     * @return 请求ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取关联的项目ID
     *
     * @return 项目ID
     */
    public String getProjectId() {
        return projectId;
    }

    /**
     * 获取关联的流程唯一引用标识
     *
     * @return 流程唯一引用标识
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 获取关联的流程版本
     *
     * @return 流程版本号
     */
    public String getWorkflowVersion() {
        return workflowVersion;
    }

    /**
     * 获取关联的触发器ID
     *
     * @return 触发器ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取请求来源的 User-Agent 信息
     *
     * @return User-Agent 字符串
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * 获取请求负载内容
     *
     * @return Webhook 请求的原始负载内容
     */
    public String getPayload() {
        return payload;
    }

    /**
     * 获取请求状态码
     *
     * @return 请求处理结果状态码
     */
    public StatusCode getStatusCode() {
        return statusCode;
    }

    /**
     * 获取错误信息
     *
     * @return 请求处理过程中的错误信息
     */
    public String getErrorMsg() {
        return errorMsg;
    }

    /**
     * 获取请求时间
     *
     * @return 请求发生的时间
     */
    public LocalDateTime getRequestTime() {
        return requestTime;
    }

    /**
     * Webhook 请求构建器
     * <p>
     * 采用建造者模式创建 WebRequest 实例，构建时自动生成唯一ID和当前请求时间。
     * </p>
     */
    public static final class Builder {
        /** 请求来源的 User-Agent 信息 */
        private String userAgent;
        /** Webhook 请求的原始负载内容 */
        private String payload;
        /** 请求处理结果状态码 */
        private StatusCode statusCode;
        /** 请求处理过程中的错误信息 */
        private String errorMsg;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 Webhook 请求构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aWebRequest() {
            return new Builder();
        }

        /**
         * 设置请求来源的 User-Agent 信息
         *
         * @param userAgent User-Agent 字符串
         * @return 当前构建器实例
         */
        public Builder userAgent(String userAgent) {
            this.userAgent = userAgent;
            return this;
        }

        /**
         * 设置请求负载内容
         *
         * @param payload Webhook 请求的原始负载内容
         * @return 当前构建器实例
         */
        public Builder payload(String payload) {
            this.payload = payload;
            return this;
        }

        /**
         * 设置请求状态码
         *
         * @param statusCode 请求处理结果状态码
         * @return 当前构建器实例
         */
        public Builder statusCode(StatusCode statusCode) {
            this.statusCode = statusCode;
            return this;
        }

        /**
         * 设置错误信息
         *
         * @param errorMsg 请求处理过程中的错误信息
         * @return 当前构建器实例
         */
        public Builder errorMsg(String errorMsg) {
            this.errorMsg = errorMsg;
            return this;
        }

        /**
         * 构建 Webhook 请求实例
         * <p>
         * 自动生成基于 UUID 的唯一标识（去除连字符），并记录当前时间为请求时间
         * </p>
         *
         * @return 构建完成的 WebRequest 实例
         */
        public WebRequest build() {
            WebRequest webRequest = new WebRequest();
            webRequest.id = UUID.randomUUID().toString().replace("-", "");
            webRequest.statusCode = this.statusCode;
            webRequest.errorMsg = this.errorMsg;
            webRequest.payload = this.payload;
            webRequest.userAgent = this.userAgent;
            webRequest.requestTime = LocalDateTime.now();
            return webRequest;
        }
    }
}
