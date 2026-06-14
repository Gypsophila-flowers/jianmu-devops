package dev.jianmu.oauth2.api.exception;


import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * 获取令牌请求参数错误异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当OAuth2获取访问令牌时请求参数错误（如授权码无效、客户端ID不匹配等）抛出此异常。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public class GetTokenRequestParameterErrorException extends BaseBusinessException {
    /**
     * 构造函数，使用默认错误消息
     */
    public GetTokenRequestParameterErrorException() {
        super(ErrorCodeEnum.GET_TOKEN_REQUEST_PARAMETER_ERROR);
    }

    /**
     * 构造函数，使用自定义错误消息
     *
     * @param msg 自定义错误消息
     */
    public GetTokenRequestParameterErrorException(String msg) {
        super(ErrorCodeEnum.GET_TOKEN_REQUEST_PARAMETER_ERROR, msg);
    }
}
