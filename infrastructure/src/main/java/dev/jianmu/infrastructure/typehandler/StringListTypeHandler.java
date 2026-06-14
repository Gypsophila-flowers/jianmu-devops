package dev.jianmu.infrastructure.typehandler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.databind.module.SimpleModule;
import dev.jianmu.infrastructure.jackson2.UnmodifiableListDeserializer;
import dev.jianmu.workflow.aggregate.definition.Start;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.List;

/**
 * 字符串列表类型处理器
 * <p>
 * 属于 infrastructure 模块 typehandler 子包，将 {@code List<String>} 与数据库 BLOB 字段互相转换。
 * 使用 Jackson JSON 序列化/反序列化。
 * </p>
 *
 * @author Daihw
 */
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {
    /** Jackson JSON 对象映射器 */
    private ObjectMapper objectMapper;

    /**
     * 构造字符串列表类型处理器，初始化 ObjectMapper 并注册不可变 List 反序列化器
     */
    @SuppressWarnings("unchecked")
    public StringListTypeHandler() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        SimpleModule module = new SimpleModule();
        Class type1 = List.of(Start.Builder.aStart().build()).getClass();
        Class type2 = List.of().getClass();
        module.addDeserializer(type1, new UnmodifiableListDeserializer());
        module.addDeserializer(type2, new UnmodifiableListDeserializer());
        this.objectMapper.registerModule(module);
    }

    /**
     * 将 BLOB 字段转换为字符串列表
     *
     * @param blob 数据库 BLOB 字段
     * @return 字符串列表，BLOB 为空或转换失败返回 null
     */
    private List<String> toNodeList(Blob blob) {
        JavaType javaType = this.objectMapper.getTypeFactory().constructCollectionType(List.class, String.class);
        if (blob == null) {
            return null;
        }
        try {
            List<String> list = this.objectMapper.readValue(blob.getBytes(1, (int) blob.length()), javaType);
            return list;
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 将字符串列表序列化为 JSON 并设置为 BLOB 参数
     *
     * @param ps        预编译语句
     * @param i         参数位置索引
     * @param parameter 字符串列表
     * @param jdbcType  JDBC 类型
     * @throws SQLException 数据库异常
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
        try {
            String str = this.objectMapper.writerFor(new TypeReference<List<String>>() {}).writeValueAsString(parameter);
            Blob blob = new SerialBlob(str.getBytes(StandardCharsets.UTF_8));
            ps.setBlob(i, blob);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据列名从结果集中获取字符串列表
     *
     * @param rs         结果集
     * @param columnName 列名
     * @return 字符串列表
     * @throws SQLException 数据库异常
     */
    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toNodeList(rs.getBlob(columnName));
    }

    /**
     * 根据列索引从结果集中获取字符串列表
     *
     * @param rs          结果集
     * @param columnIndex 列索引
     * @return 字符串列表
     * @throws SQLException 数据库异常
     */
    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toNodeList(rs.getBlob(columnIndex));
    }

    /**
     * 根据列索引从存储过程结果中获取字符串列表
     *
     * @param cs          存储过程语句
     * @param columnIndex 列索引
     * @return 字符串列表
     * @throws SQLException 数据库异常
     */
    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toNodeList(cs.getBlob(columnIndex));
    }
}
