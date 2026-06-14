package dev.jianmu.infrastructure.client;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * HMAC-SHA1 签名工具类
 * <p>
 * 属于 infrastructure 模块 client 子包，提供 HMAC-SHA1 签名功能。
 * 用于注册中心 API 请求的签名认证。
 * </p>
 *
 * @author Ethan Liu
 */
public class HmacSha1 {
    /**
     * 定义加密方式
     * MAC算法可选以下多种算法
     * <pre>
     * HmacMD5
     * HmacSHA1
     * HmacSHA256
     * HmacSHA384
     * HmacSHA512
     * </pre>
     */
    private static final String KEY_MAC_SHA1 = "HmacSHA1";
    
    /**
     * 使用 HMAC-SHA1 算法对文本进行签名
     *
     * @param encryptText 待签名的文本
     * @param encryptKey  签名密钥
     * @return 十六进制格式的签名字符串
     * @throws UnsupportedEncodingException 编码不支持异常
     * @throws NoSuchAlgorithmException     算法不存在异常
     * @throws InvalidKeyException          密钥无效异常
     */
    public static String encrypt(String encryptText, String encryptKey) throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        byte[] text = encryptText.getBytes(StandardCharsets.UTF_8);
        byte[] keyData = encryptKey.getBytes(StandardCharsets.UTF_8);

        SecretKeySpec secretKey = new SecretKeySpec(keyData, KEY_MAC_SHA1);
        Mac mac = Mac.getInstance(secretKey.getAlgorithm());
        mac.init(secretKey);
        return byte2hex(mac.doFinal(text));
    }

    /**
     * 将字节数组转换为十六进制字符串
     *
     * @param b 字节数组
     * @return 十六进制字符串
     */
    private static String byte2hex(byte[] b) {
        StringBuilder hs = new StringBuilder();
        String stmp;
        for (int n = 0; b != null && n < b.length; n++) {
            stmp = Integer.toHexString(b[n] & 0XFF);
            if (stmp.length() == 1)
                hs.append('0');
            hs.append(stmp);
        }
        return hs.toString();
    }
}
