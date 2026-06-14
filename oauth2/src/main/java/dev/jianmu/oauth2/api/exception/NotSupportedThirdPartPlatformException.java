package dev.jianmu.oauth2.api.exception;

import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * 不支持的第三方平台异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当配置的第三方平台类型不在支持的范围内（Gitee、Gitlink、GitLab、Gitea）时抛出此异常。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public class NotSupportedThirdPartPlatformException extends BaseBusinessException {
    /**
     * 构造函数，使用默认错误消息
     */
    public NotSupportedThirdPartPlatformException() {
        super(ErrorCodeEnum.NOT_SUPPORTED_THIRD_PART_PLATFORM);
    }
}
