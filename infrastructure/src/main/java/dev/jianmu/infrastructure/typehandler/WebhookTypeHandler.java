package dev.jianmu.infrastructure.typehandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import dev.jianmu.trigger.aggregate.Webhook;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;

/**
 * Webhook 类型处理器
 * <p>
 * 属于 infrastructure 模块 typehandler 子包，将 {@link Webhook} 对象与数据库 BLOB 字段互相转换。
 * 使用 Jackson JSON 序列化/反序列化，启用默认类型信息以支持多态。
 * </p>
 *
 * @author Ethan Liu
 */
public class WebhookTypeHandler extends BaseTypeHandler<Webhook> {
    /** Jackson JSON 对象映射器 */
    private final ObjectMapper objectMapper;

    /**
     * 构造 Webhook 类型处理器，初始化 ObjectMapper 并启用默认类型信息
     */
    public WebhookTypeHandler() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
    }

    /**
     * 将 BLOB 字段转换为 Webhook 对象
     *
     * @param blob 数据库 BLOB 字段
     * @return Webhook 对象，BLOB 为空或转换失败返回 null
     */
    private Webhook toWebhook(Blob blob) {
        try {
            if (blob == null) {
                return null;
            }
            Webhook webhook = this.objectMapper.readValue(blob.getBytes(1, (int) blob.length()), Webhook.class);
            return webhook;
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 将 Webhook 对象序列化为 JSON 并设置为 BLOB 参数
     *
     * @param ps       预编译语句
     * @param i        参数位置索引
     * @param webhook  Webhook 对象
     * @param jdbcType JDBC 类型
     * @throws SQLException 数据库异常
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Webhook webhook, JdbcType jdbcType) throws SQLException {
        try {
            String webhookString = this.objectMapper.writeValueAsString(webhook);
            Blob blob = new SerialBlob(webhookString.getBytes(StandardCharsets.UTF_8));
            ps.setBlob(i, blob);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据列名从结果集中获取 Webhook 对象
     *
     * @param rs         结果集
     * @param columnName 列名
     * @return Webhook 对象
     * @throws SQLException 数据库异常
     */
    @Override
    public Webhook getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toWebhook(rs.getBlob(columnName));
    }

    /**
     * 根据列索引从结果集中获取 Webhook 对象
     *
     * @param rs          结果集
     * @param columnIndex 列索引
     * @return Webhook 对象
     * @throws SQLException 数据库异常
     */
    @Override
    public Webhook getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toWebhook(rs.getBlob(columnIndex));
    }

    /**
     * 根据列索引从存储过程结果中获取 Webhook 对象
     *
     * @param cs          存储过程语句
     * @param columnIndex 列索引
     * @return Webhook 对象
     * @throws SQLException 数据库异常
     */
    @Override
    public Webhook getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toWebhook(cs.getBlob(columnIndex));
    }
}
