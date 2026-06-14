package dev.jianmu.infrastructure.typehandler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.databind.module.SimpleModule;
import dev.jianmu.infrastructure.jackson2.UnmodifiableSetDeserializer;
import dev.jianmu.node.definition.aggregate.NodeParameter;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 节点参数列表类型处理器
 * <p>
 * 属于 infrastructure 模块 typehandler 子包，将 {@code List<NodeParameter>} 与数据库 BLOB 字段互相转换。
 * 使用 Jackson JSON 序列化/反序列化，注册不可变 Set 反序列化器，启用默认类型信息以支持多态。
 * </p>
 *
 * @author Ethan Liu
 */
public class NodeParameterListTypeHandler extends BaseTypeHandler<List<NodeParameter>> {
    /** Jackson JSON 对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 构造节点参数列表类型处理器，初始化 ObjectMapper 并注册不可变 Set 反序列化器
     */
    public NodeParameterListTypeHandler() {
        this.objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        SimpleModule module = new SimpleModule();
        Map<String, String> aMap = new HashMap<>();
        Class type1 = Set.of(NodeParameter.Builder.aNodeParameter().build()).getClass();
        Class type2 = Set.of().getClass();
        Class type3 = aMap.keySet().getClass();
        module.addDeserializer(type1, new UnmodifiableSetDeserializer());
        module.addDeserializer(type2, new UnmodifiableSetDeserializer());
        module.addDeserializer(type3, new UnmodifiableSetDeserializer());
        this.objectMapper.registerModule(module);
    }

    /**
     * 将 BLOB 字段转换为 NodeParameter 列表
     *
     * @param blob 数据库 BLOB 字段
     * @return NodeParameter 列表，转换失败返回 null
     */
    private List<NodeParameter> toNodeParameterSet(Blob blob) {
        JavaType javaType = this.objectMapper.getTypeFactory().constructCollectionType(List.class, NodeParameter.class);
        try {
            List<NodeParameter> nodeParameters = this.objectMapper.readValue(blob.getBytes(1, (int) blob.length()), javaType);
            return nodeParameters;
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 将 NodeParameter 列表序列化为 JSON 并设置为 BLOB 参数
     *
     * @param ps              预编译语句
     * @param i               参数位置索引
     * @param nodeParameters  NodeParameter 列表
     * @param jdbcType        JDBC 类型
     * @throws SQLException 数据库异常
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<NodeParameter> nodeParameters, JdbcType jdbcType) throws SQLException {
        try {
            String parameters = this.objectMapper.writerFor(new TypeReference<List<NodeParameter>>() {}).writeValueAsString(nodeParameters);
            Blob blob = new SerialBlob(parameters.getBytes(StandardCharsets.UTF_8));
            ps.setBlob(i, blob);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据列名从结果集中获取 NodeParameter 列表
     *
     * @param rs         结果集
     * @param columnName 列名
     * @return NodeParameter 列表
     * @throws SQLException 数据库异常
     */
    @Override
    public List<NodeParameter> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toNodeParameterSet(rs.getBlob(columnName));
    }

    /**
     * 根据列索引从结果集中获取 NodeParameter 列表
     *
     * @param rs          结果集
     * @param columnIndex 列索引
     * @return NodeParameter 列表
     * @throws SQLException 数据库异常
     */
    @Override
    public List<NodeParameter> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toNodeParameterSet(rs.getBlob(columnIndex));
    }

    /**
     * 根据列索引从存储过程结果中获取 NodeParameter 列表
     *
     * @param cs          存储过程语句
     * @param columnIndex 列索引
     * @return NodeParameter 列表
     * @throws SQLException 数据库异常
     */
    @Override
    public List<NodeParameter> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toNodeParameterSet(cs.getBlob(columnIndex));
    }
}
