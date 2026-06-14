package dev.jianmu.infrastructure.typehandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import dev.jianmu.project.aggregate.Credential;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;

/**
 * 凭证类型处理器
 * <p>
 * 属于 infrastructure 模块 typehandler 子包，将 {@link Credential} 对象与数据库 BLOB 字段互相转换。
 * 使用 Jackson JSON 序列化/反序列化，启用默认类型信息以支持多态凭证类型。
 * </p>
 *
 * @author Ethan Liu
 */
public class CredentialTypeHandler extends BaseTypeHandler<Credential> {
    /** Jackson JSON 对象映射器 */
    private final ObjectMapper objectMapper;

    /**
     * 构造凭证类型处理器，初始化 ObjectMapper 并启用默认类型信息
     */
    public CredentialTypeHandler() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
    }

    /**
     * 将 BLOB 字段转换为 Credential 对象
     *
     * @param blob 数据库 BLOB 字段
     * @return Credential 对象，转换失败返回 null
     */
    private Credential toCredential(Blob blob) {
        try {
            Credential credential = this.objectMapper.readValue(blob.getBytes(1, (int) blob.length()), Credential.class);
            return credential;
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 将 Credential 对象序列化为 JSON 并设置为 BLOB 参数
     *
     * @param ps         预编译语句
     * @param i          参数位置索引
     * @param credential Credential 对象
     * @param jdbcType   JDBC 类型
     * @throws SQLException 数据库异常
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Credential credential, JdbcType jdbcType) throws SQLException {
        try {
            String credentialString = this.objectMapper.writeValueAsString(credential);
            Blob blob = new SerialBlob(credentialString.getBytes(StandardCharsets.UTF_8));
            ps.setBlob(i, blob);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据列名从结果集中获取 Credential 对象
     *
     * @param rs         结果集
     * @param columnName 列名
     * @return Credential 对象
     * @throws SQLException 数据库异常
     */
    @Override
    public Credential getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toCredential(rs.getBlob(columnName));
    }

    /**
     * 根据列索引从结果集中获取 Credential 对象
     *
     * @param rs          结果集
     * @param columnIndex 列索引
     * @return Credential 对象
     * @throws SQLException 数据库异常
     */
    @Override
    public Credential getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toCredential(rs.getBlob(columnIndex));
    }

    /**
     * 根据列索引从存储过程结果中获取 Credential 对象
     *
     * @param cs          存储过程语句
     * @param columnIndex 列索引
     * @return Credential 对象
     * @throws SQLException 数据库异常
     */
    @Override
    public Credential getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toCredential(cs.getBlob(columnIndex));
    }
}
